package audit.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;


@ConfigurationProperties(prefix = "audit.datasource")
public class AuditDataSourceProperties {
    private String url;
    private String username;
    private String password;
    private String driverClassName;

    // IMPORTANT: Getters and Setters are required!
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDriverClassName() { return driverClassName; }
    public void setDriverClassName(String driverClassName) { this.driverClassName = driverClassName; }

    public DataSourceBuilder<?> initializeDataSourceBuilder() {
        return DataSourceBuilder.create()
                .url(url)
                .username(username)
                .password(password)
                .driverClassName(driverClassName);
    }
}