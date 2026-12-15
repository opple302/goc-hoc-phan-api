package com.nhom3.gochocphan;

import org.bson.Document;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import java.util.List;

@SpringBootApplication
public class GocHocPhanApplication {

    public static void main(String[] args) {
        SpringApplication.run(GocHocPhanApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(MongoTemplate mongo) {
        return args -> {
            if (mongo.count(new Query(), "users") == 0) {
                seedDefaultData(mongo);
            }
        };
    }

    public static void seedDefaultData(MongoTemplate mongo) {
        mongo.dropCollection("users");
        mongo.dropCollection("courses");
        mongo.dropCollection("posts");
        mongo.dropCollection("comments");
        mongo.dropCollection("counters");

        mongo.insert(List.of(
                new Document("id", 1).append("name", "Minh Anh").append("code", "SV2401").append("role", "ADMIN"),
                new Document("id", 2).append("name", "Đức Huy").append("code", "SV2402").append("role", "SINH_VIEN"),
                new Document("id", 3).append("name", "Thu Trang").append("code", "SV2403").append("role", "SINH_VIEN"),
                new Document("id", 4).append("name", "Quang Nam").append("code", "SV2404").append("role", "SINH_VIEN"),
                new Document("id", 5).append("name", "Lan Phương").append("code", "SV2405").append("role", "SINH_VIEN")
        ), "users");

        mongo.insert(List.of(
                new Document("id", 1).append("name", "Cơ sở dữ liệu"),
                new Document("id", 2).append("name", "Cấu trúc dữ liệu"),
                new Document("id", 3).append("name", "Mạng máy tính")
        ), "courses");

        mongo.insert(List.of(
                new Document("id", 1).append("u", 1).append("m", 1).append("k", "HOI_DAP")
                        .append("t", "Khi nào một bảng đạt chuẩn 3NF?")
                        .append("b", "Mình hay nhầm giữa 2NF và 3NF, ai có ví dụ dễ hiểu không?")
                        .append("url", "").append("pin", true).append("up", List.of(2, 3)).append("sv", List.of(1)).append("best", 11),
                new Document("id", 2).append("u", 3).append("m", 1).append("k", "TAI_LIEU")
                        .append("t", "Tóm tắt các loại JOIN")
                        .append("b", "INNER JOIN lấy dòng khớp ở cả hai bảng. LEFT JOIN giữ toàn bộ bảng bên trái.")
                        .append("url", "").append("pin", false).append("up", List.of(1, 4, 5)).append("sv", List.of(1, 2)).append("best", 0),
                new Document("id", 3).append("u", 4).append("m", 2).append("k", "HOI_DAP")
                        .append("t", "Vì sao quicksort có lúc chạy O(n²)?")
                        .append("b", "Mảng đã sắp xếp sẵn thì chạy rất chậm.")
                        .append("url", "").append("pin", false).append("up", List.of(5)).append("sv", List.of()).append("best", 0),
                new Document("id", 4).append("u", 5).append("m", 3).append("k", "HOI_DAP")
                        .append("t", "TCP khác UDP ở điểm nào?")
                        .append("b", "Cần phân biệt để ôn giữa kỳ.")
                        .append("url", "").append("pin", false).append("up", List.of()).append("sv", List.of()).append("best", 0)
        ), "posts");

        mongo.insert(List.of(
                new Document("id", 11).append("p", 1).append("u", 2).append("t", "3NF là đã đạt 2NF và không có thuộc tính không khóa nào phụ thuộc bắc cầu vào khóa.").append("par", 0),
                new Document("id", 12).append("p", 1).append("u", 1).append("t", "Cảm ơn, mình hiểu rồi!").append("par", 11),
                new Document("id", 13).append("p", 3).append("u", 2).append("t", "Do chọn chốt là phần tử đầu. Thử chọn chốt ngẫu nhiên.").append("par", 0)
        ), "comments");

        mongo.insert(List.of(
                new Document("_id", "users").append("seq", 5),
                new Document("_id", "courses").append("seq", 3),
                new Document("_id", "posts").append("seq", 100),
                new Document("_id", "comments").append("seq", 100)
        ), "counters");
    }
}