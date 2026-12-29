/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.config;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path; //keep
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

/** A small JSON based config file. It's able to contain comments, which describe the values, and gets rewritten whenever a value is missing or invalid. */
final class ConfigFile
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String INDENT = "  ";

    private final Path path;
    private final List<Section> sections = new ArrayList<>();

    ConfigFile(Path path) {
        this.path = path;
    }

    /** Adds all static {@link ConfigValue} fields of a class to the config. */
    void addClass(String parent, Class<?> cls) {
        this.sections.add(new Section(getPath(parent, cls), cls, null));
    }

    /** Adds all {@link ConfigValue} fields for each constant of an enum to the config, except for constants that aren't valid. */
    <E extends Enum<E>> void addEnum(String parent, Class<E> cls, Predicate<E> isValid) {
        List<String> path = getPath(parent, cls);
        this.sections.add(new Section(path, cls, null));
        for( E constant : cls.getEnumConstants() ) {
            if( isValid.test(constant) ) {
                List<String> constPath = new ArrayList<>(path);
                constPath.add(constant.name().toLowerCase(Locale.ROOT));
                this.sections.add(new Section(constPath, cls, constant));
            }
        }
    }

    private static List<String> getPath(String parent, Class<?> cls) {
        ConfigCategory category = cls.getAnnotation(ConfigCategory.class);
        List<String> path = new ArrayList<>();
        if( !parent.isEmpty() ) {
            path.addAll(Arrays.asList(parent.split("/")));
        }
        path.add(category.name());
        return path;
    }

    void load() {
        JsonObject root = new JsonObject();
        if( Files.exists(this.path) ) {
            try( JsonReader reader = new JsonReader(Files.newBufferedReader(this.path)) ) {
                reader.setStrictness(Strictness.LENIENT);
                if( JsonParser.parseReader(reader) instanceof JsonObject obj ) {
                    root = obj;
                }
            } catch( IOException | JsonParseException ex ) {
                CsmConstants.LOG.error("Cannot read config file {}, the default values will be used!", this.path, ex);
                return;
            }
        }

        boolean needsSave = !Files.exists(this.path);
        for( Section section : this.sections ) {
            JsonObject obj = root;
            for( String key : section.path ) {
                obj = obj != null && obj.get(key) instanceof JsonObject child ? child : null;
            }
            for( Field field : section.getFields() ) {
                needsSave |= !section.read(field, obj != null ? obj.get(field.getName()) : null);
            }
        }

        if( needsSave ) {
            this.save();
        }
    }

    private void save() {
        Node root = new Node("");
        for( Section section : this.sections ) {
            Node node = root;
            for( String key : section.path ) {
                node = node.children.computeIfAbsent(key, k -> new Node(""));
            }
            if( section.instance == null ) {
                node.comment = section.cls.getAnnotation(ConfigCategory.class).comment();
            }
            for( Field field : section.getFields() ) {
                node.values.put(field.getName(), section.write(field));
            }
        }

        StringBuilder sb = new StringBuilder("{\n");
        root.write(sb, INDENT);
        sb.append("}\n");

        try {
            Files.createDirectories(this.path.getParent());
            Files.writeString(this.path, sb.toString());
        } catch( IOException ex ) {
            CsmConstants.LOG.error("Cannot save config file {}!", this.path, ex);
        }
    }

    private record Section(List<String> path, Class<?> cls, @Nullable Object instance)
    {
        List<Field> getFields() {
            return Arrays.stream(this.cls.getDeclaredFields())
                         .filter(field -> field.isAnnotationPresent(ConfigValue.class) && Modifier.isStatic(field.getModifiers()) == (this.instance == null))
                         .toList();
        }

        /** Reads the value and sets the field with it. Returns false if the value is missing or invalid. */
        boolean read(Field field, @Nullable JsonElement value) {
            if( !(value instanceof JsonPrimitive primitive) ) {
                return false;
            }

            ConfigValue info = field.getAnnotation(ConfigValue.class);
            try {
                if( field.getType() == boolean.class ) {
                    if( !primitive.isBoolean() ) {
                        return false;
                    }
                    field.setBoolean(this.instance, primitive.getAsBoolean());
                    return true;
                }

                double val = primitive.getAsDouble();
                double clamped = Math.max(info.min(), Math.min(info.max(), val));
                if( field.getType() == int.class ) {
                    field.setInt(this.instance, (int) clamped);
                } else {
                    field.setFloat(this.instance, (float) clamped);
                }
                return val == clamped;
            } catch( NumberFormatException ex ) {
                return false;
            } catch( IllegalAccessException ex ) {
                throw new IllegalStateException("Config field " + field + " needs to be public and not final", ex);
            }
        }

        String[] write(Field field) {
            ConfigValue info = field.getAnnotation(ConfigValue.class);
            try {
                String comment = info.comment();
                if( Double.isFinite(info.min()) || Double.isFinite(info.max()) ) {
                    comment += " [range: " + (Double.isFinite(info.min()) ? format(info.min()) : "*") + " ~ " + (Double.isFinite(info.max()) ? format(info.max()) : "*") + ']';
                }
                return new String[] { comment, GSON.toJson(field.get(this.instance)) };
            } catch( IllegalAccessException ex ) {
                throw new IllegalStateException("Config field " + field + " needs to be public", ex);
            }
        }

        private static String format(double val) {
            return val == Math.rint(val) ? Long.toString((long) val) : Double.toString(val);
        }
    }

    private static final class Node
    {
        String comment;
        final Map<String, String[]> values = new LinkedHashMap<>();
        final Map<String, Node> children = new LinkedHashMap<>();

        Node(String comment) {
            this.comment = comment;
        }

        void write(StringBuilder sb, String indent) {
            int remaining = this.values.size() + this.children.size();
            for( Map.Entry<String, String[]> value : this.values.entrySet() ) {
                sb.append(indent).append("// ").append(value.getValue()[0]).append('\n')
                  .append(indent).append(GSON.toJson(value.getKey())).append(": ").append(value.getValue()[1]).append(--remaining > 0 ? ",\n" : "\n");
            }
            for( Map.Entry<String, Node> child : this.children.entrySet() ) {
                if( !child.getValue().comment.isEmpty() ) {
                    sb.append(indent).append("// ").append(child.getValue().comment).append('\n');
                }
                sb.append(indent).append(GSON.toJson(child.getKey())).append(": {\n");
                child.getValue().write(sb, indent + INDENT);
                sb.append(indent).append(--remaining > 0 ? "},\n" : "}\n");
            }
        }
    }
}
