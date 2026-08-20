package cn.srclink.config;

import cn.srclink.config.exceptions.ConfigProviderExistsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public final class ConfigService implements Serializable {
    private static final Logger log = LoggerFactory.getLogger(ConfigService.class);
    private final List<ConfigProvider> providers = new ArrayList<>();
    private boolean sorted = false;

    public ConfigService(ConfigService source) {
        this.addProviders(source.providers);
        sorted = false;
    }

    public static ConfigService copy(ConfigService source) {
        return new ConfigService(source);
    }

    public ConfigService copy() {
        return ConfigService.copy(this);
    }

    public void addProvider(ConfigProvider provider) throws RuntimeException {
        String uniqueId = provider.getUniqueId();
        if (providers.stream().anyMatch(configProvider -> configProvider.getUniqueId().equals(uniqueId))) {
            throw new ConfigProviderExistsException(uniqueId);
        }
        providers.add(provider);
        sorted = false;
    }

    public boolean removeProvider(ConfigProvider provider) throws RuntimeException {
        String uniqueId = provider.getUniqueId();
        return providers.removeIf(configProvider -> configProvider.getUniqueId().equals(uniqueId));
    }

    public void addProviders(Iterable<ConfigProvider> providers) {
        for (ConfigProvider configProvider : providers) {
            try {
                addProvider(configProvider);
            } catch (ConfigProviderExistsException e) {
                log.warn("Config provider {}({}) already exists.", configProvider.getName(), configProvider.getUniqueId());
            }
        }
        sorted = false;
    }

    private void sort() {
        if (sorted) return;
        providers.sort(
                Comparator
                        .comparingInt(ConfigProvider::getPriority)
                        .reversed()
                        .thenComparing(ConfigProvider::getUniqueId)
        );
        sorted = true;
    }

    private boolean isSimpleType(Class<?> clazz) {
        List<Class<?>> classes = List.of(
                String.class,
                Integer.class,
                Long.class,
                Boolean.class,
                Byte.class,
                Character.class,
                Float.class,
                Double.class
        );
        return clazz.isPrimitive() || classes.stream().anyMatch(clazz::isAssignableFrom);
    }

    private <T> T convert(Map<String, Object> map, Class<T> clazz) {
        if (map == null) return null;
        T result;
        try {
            result = clazz.getDeclaredConstructor().newInstance();
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException |
                 NoSuchMethodException e) {
            log.warn("Cannot create {} with reflect", clazz.getName());
            return null;
        }
        map.forEach((k, v) -> {
            Field field;
            try {
                field = clazz.getDeclaredField(k);
            } catch (NoSuchFieldException e) {
                log.warn("Field {} was not declared in class {}", k, clazz.getName());
                return;
            }
            field.setAccessible(true);
            Class<?> type = field.getType();
            try {
                if (!isSimpleType(type)) {
                    if (v instanceof Map<?, ?> vmap) {
                        Map<String, Object> rmap = new HashMap<>();
                        vmap.forEach((key, value) -> {
                            if (key instanceof String) {
                                rmap.put((String) key, value);
                            }
                        });
                        field.set(result, convert(rmap, type));
                    }
                } else {
                    field.set(result, type.cast(v));
                }
            } catch (IllegalAccessException e) {
                log.warn("Field {}::{} was not writable with reflect", field.getName(), clazz.getName());
            }
        });
        return result;
    }

    public <T> T getConfig(String key, Class<T> clazz) {
        return getConfig(key, clazz, null);
    }

    public <T> T getConfig(String key, Class<T> clazz, T defaultValue) {
        T result = defaultValue;
        boolean simple = isSimpleType(clazz);
        sort();
        for (ConfigProvider configProvider : providers) {
            T ret;
            if (!simple) {
                Map<?, ?> config = configProvider.getConfig(key, Map.class);
                Map<String, Object> map = new HashMap<>();
                config.forEach((k, v) -> {
                    if (k instanceof String) {
                        map.put((String) k, v);
                    }
                });
                ret = convert(map, clazz);
            } else {
                ret = configProvider.getConfig(key, clazz);
            }
            if (ret != null) {
                result = ret;
                break;
            }
        }
        return result;
    }
}
