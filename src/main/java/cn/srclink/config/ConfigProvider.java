package cn.srclink.config;

public interface ConfigProvider {
    String getUniqueId();

    int getPriority();

    String getName();

    <T> T getConfig(String key, Class<T> clazz);
}
