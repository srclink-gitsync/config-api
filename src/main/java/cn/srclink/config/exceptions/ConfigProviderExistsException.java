package cn.srclink.config.exceptions;

public class ConfigProviderExistsException extends RuntimeException {
    public ConfigProviderExistsException(String uniqueId) {
        super(String.format("ConfigProvider %s already exists!", uniqueId));
    }
}
