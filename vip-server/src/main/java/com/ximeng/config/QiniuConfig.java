package com.ximeng.config;


import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class QiniuConfig {

    @Value("${qiniu.accessKey}")
    private String accessKey;
    @Value("${qiniu.secretKey}")
    private String secretKey;
    @Value("${qiniu.bucketName}")
    private String bucketName;
    @Value("${qiniu.domain}")
    private String domain;

    @Bean
    public UploadManager getUploadManager(){
        System.out.println("初始化七牛云配置");
        com.qiniu.storage.Configuration configuration = new com.qiniu.storage.Configuration(Region.autoRegion());
        return new UploadManager(configuration);
    }


}
