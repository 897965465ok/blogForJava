package com.jiang.blog.utils;

import io.minio.MinioClient;
import io.minio.ObjectStat;
import io.minio.PutObjectOptions;
import io.minio.Result;
import io.minio.errors.XmlParserException;
import io.minio.messages.Bucket;
import io.minio.messages.Item;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Service
public class MinioServiceClient implements InitializingBean {
    @Value(value = "${minio.endpoint}")
    private String serverUrl;
    @Value(value = "${minio.bucket}")
    private String bucket;

    @Value(value = "${minio.host}")
    private String host;

    @Value(value = "${minio.endpoint}")
    private String url;

    @Value(value = "${minio.accessKey}")
    private String accessKey;

    @Value(value = "${minio.secretKey}")
    private String secretKey;

    private MinioClient minioClient;

    @Override
    public void afterPropertiesSet() {
        Assert.hasText(url, "Minio url 为空");
        Assert.hasText(accessKey, "Minio accessKey为空");
        Assert.hasText(secretKey, "Minio secretKey为空");
        try {
            this.minioClient = new MinioClient(this.serverUrl, this.accessKey, this.secretKey);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * 上传
     */
    public String putObject(MultipartFile multipartFile) {
        return putObject(multipartFile, multipartFile != null ? multipartFile.getOriginalFilename() : null);
    }

    /**
     * 按指定对象名上传
     */
    public String putObject(MultipartFile multipartFile, String objectName) {
        if (multipartFile == null || objectName == null || objectName.trim().isEmpty()) {
            throw new IllegalArgumentException("上传文件或文件名不能为空");
        }
        // bucket 不存在，创建
        try {
            boolean exists = minioClient.bucketExists(this.bucket);

            if (!exists) {
                minioClient.makeBucket(this.bucket);
            }
            try (InputStream inputStream = multipartFile.getInputStream()) {
                String safeName = objectName.replace('\\', '/');
                int slash = safeName.lastIndexOf('/');
                if (slash >= 0) {
                    safeName = safeName.substring(slash + 1);
                }
                if (safeName.isEmpty() || safeName.contains("..")) {
                    throw new IllegalArgumentException("非法文件名: " + objectName);
                }
                PutObjectOptions putObjectOptions = new PutObjectOptions(multipartFile.getSize(), -1L);
                putObjectOptions.setContentType(multipartFile.getContentType());

                minioClient.putObject(this.bucket, safeName, inputStream, putObjectOptions);
                String fileName = UriUtils.encode(safeName, StandardCharsets.UTF_8);

                // 返回访问路径
                return serverUrl + "/" + bucket + "/" + fileName;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 文件下载
     */
    public void download(String fileName, HttpServletResponse response) {
        try {
            ObjectStat stat = minioClient.statObject(bucket, fileName);
            try (InputStream inputStream = minioClient.getObject(bucket, fileName)) {
                response.setContentType(stat.contentType());
                response.setCharacterEncoding("UTF-8");
                response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
                IOUtils.copy(inputStream, response.getOutputStream());
            }
        } catch (Exception e) {
            throw new RuntimeException("下载文件失败: " + fileName, e);
        }
    }

    /**
     * 列出所有存储桶名称
     *
     * @return
     * @throws Exception
     */
    public List<String> listBucketNames() {
        List<Bucket> bucketList = listBuckets();
        List<String> bucketListName = new ArrayList<>();
        for (Bucket bucket : bucketList) {
            bucketListName.add(bucket.name());
        }
        return bucketListName;
    }

    /**
     * 查看所有桶
     *
     * @return
     * @throws Exception
     */
    public List<Bucket> listBuckets() {
        try {
            return minioClient.listBuckets();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 检查存储桶是否存在
     *
     * @param bucketName
     * @return
     * @throws Exception
     */
    public boolean bucketExists(String bucketName) {
        try {
            boolean flag = minioClient.bucketExists(bucketName);
            if (flag) {
                return true;
            }
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 创建存储桶
     *
     * @param bucketName
     * @return
     * @throws Exception
     */
    public boolean makeBucket(String bucketName) {
        boolean flag = bucketExists(bucketName);
        if (!flag) {
            try {
                minioClient.makeBucket(bucketName);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return true;
        } else {
            return false;
        }
    }

    /**
     * 删除桶
     *
     * @param bucketName
     * @return
     * @throws Exception
     */
    public boolean removeBucket(String bucketName) {
        boolean flag = bucketExists(bucketName);
        if (flag) {
            Iterable<Result<Item>> myObjects = listObjects(bucketName);
            try {
                for (Result<Item> result : myObjects) {
                    Item item = result.get();
                    // 有对象文件，则删除失败
                    if (item.size() > 0) {
                        return false;
                    }
                }
                // 删除存储桶，注意，只有存储桶为空时才能删除成功。
                minioClient.removeBucket(bucketName);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            flag = bucketExists(bucketName);
            if (!flag) {
                return true;
            }

        }
        return false;
    }

    /**
     * 列出存储桶中的所有对象
     *
     * @param bucketName 存储桶名称
     * @return
     */
    public Iterable<Result<Item>> listObjects(String bucketName) {
        try {
            boolean flag = bucketExists(bucketName);
            if (flag) {
                return minioClient.listObjects(bucketName);
            }
            return Collections.emptyList();
        } catch (XmlParserException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 列出存储桶中的所有对象名称
     *
     * @param bucketName 存储桶名称
     * @return
     * @throws Exception
     */
    public List<String> listObjectNames(String bucketName) {
        List<String> listObjectNames = new ArrayList<>();

        boolean flag = bucketExists(bucketName);

        if (flag) {
            Iterable<Result<Item>> myObjects = listObjects(bucketName);

            for (Result<Item> result : myObjects) {

                Item item = null;

                try {

                    item = result.get();

                } catch (Exception e) {

                    throw new RuntimeException(e);

                }

                    listObjectNames.add(UriUtils.decode(item.objectName(), StandardCharsets.UTF_8.name()));

            }

        }
        return listObjectNames;
    }

    /**
     * 删除一个对象
     *
     * @param objectName 存储桶里的对象名称
     * @throws Exception
     */
    public boolean removeObject(String objectName) {
        if (objectName == null || objectName.trim().isEmpty()) {
            return false;
        }
        try {
            if (!bucketExists(this.bucket)) {
                return false;
            }
            minioClient.statObject(this.bucket, objectName);
            minioClient.removeObject(this.bucket, objectName);
            return true;
        } catch (io.minio.errors.ErrorResponseException e) {
            if (e.errorResponse() != null && "NoSuchKey".equals(e.errorResponse().errorCode().code())) {
                return false;
            }
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 文件访问路径
     *
     * @param bucketName 存储桶名称
     * @param objectName 存储桶里的对象名称
     * @return
     * @throws Exception
     */
    public String getObjectUrl(String bucketName, String objectName) {
        boolean flag = bucketExists(bucketName);
        String url = "";
        if (flag) {
            try {
                url = minioClient.getObjectUrl(bucketName, objectName);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return url;
    }
}