package com.nhom3.gochocphan;

import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HocPhanController {

    private final MongoTemplate mongo;

    public HocPhanController(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    private int nextId(String seqName) {
        Document counter = mongo.findAndModify(
                Query.query(Criteria.where("_id").is(seqName)),
                new Update().inc("seq", 1),
                FindAndModifyOptions.options().returnNew(true).upsert(true),
                Document.class, "counters"
        );
        return counter.getInteger("seq");
    }

    private Query cleanQuery() {
        Query q = new Query();
        q.fields().exclude("_id");
        return q;
    }

    @GetMapping("/init")
    public Map<String, Object> getAllData() {
        Query pq = cleanQuery().with(Sort.by(Sort.Order.desc("pin"), Sort.Order.desc("id")));
        Query cq = cleanQuery().with(Sort.by(Sort.Order.asc("id")));
        return Map.of(
                "users", mongo.find(cleanQuery(), Document.class, "users"),
                "courses", mongo.find(cleanQuery(), Document.class, "courses"),
                "posts", mongo.find(pq, Document.class, "posts"),
                "comments", mongo.find(cq, Document.class, "comments")
        );
    }

    @PostMapping("/users")
    public Document createUser(@RequestBody Map<String, String> body) {
        int id = nextId("users");
        String code = body.getOrDefault("code", "").trim().toUpperCase();
        if (code.isEmpty()) code = "SV" + (2400 + id);
        Document user = new Document("id", id)
                .append("name", body.get("name").trim())
                .append("code", code)
                .append("role", "SINH_VIEN");
        mongo.insert(user, "users");
        user.remove("_id");
        return user;
    }

    @PostMapping("/courses")
    public Document createCourse(@RequestBody Map<String, String> body) {
        Document course = new Document("id", nextId("courses"))
                .append("name", body.get("name").trim());
        mongo.insert(course, "courses");
        course.remove("_id");
        return course;
    }

    @PostMapping("/posts")
    public Document createPost(@RequestBody Map<String, Object> body) {
        Document post = new Document("id", nextId("posts"))
                .append("u", ((Number) body.get("u")).intValue())
                .append("m", ((Number) body.get("m")).intValue())
                .append("k", body.get("k"))
                .append("t", body.get("t"))
                .append("b", body.getOrDefault("b", ""))
                .append("url", body.getOrDefault("url", ""))
                .append("pin", false)
                .append("up", new ArrayList<Integer>())
                .append("sv", new ArrayList<Integer>())
                .append("best", 0);
        mongo.insert(post, "posts");
        post.remove("_id");
        return post;
    }

    @PatchMapping("/posts/{id}/pin")
    public Map<String, Object> togglePin(@PathVariable int id) {
        Query q = Query.query(Criteria.where("id").is(id));
        Document post = mongo.findOne(q, Document.class, "posts");
        boolean nextPin = post != null && !Boolean.TRUE.equals(post.getBoolean("pin"));
        mongo.updateFirst(q, new Update().set("pin", nextPin), "posts");
        return Map.of("pin", nextPin);
    }

    @DeleteMapping("/posts/{id}")
    public Map<String, Object> deletePost(@PathVariable int id) {
        mongo.remove(Query.query(Criteria.where("id").is(id)), "posts");
        mongo.remove(Query.query(Criteria.where("p").is(id)), "comments");
        return Map.of("ok", true);
    }

    @PostMapping("/comments")
    public Document createComment(@RequestBody Map<String, Object> body) {
        Document com = new Document("id", nextId("comments"))
                .append("p", ((Number) body.get("p")).intValue())
                .append("u", ((Number) body.get("u")).intValue())
                .append("t", body.get("t"))
                .append("par", ((Number) body.getOrDefault("par", 0)).intValue());
        mongo.insert(com, "comments");
        com.remove("_id");
        return com;
    }

    @DeleteMapping("/comments/{id}")
    public Map<String, Object> deleteComment(@PathVariable int id) {
        mongo.remove(Query.query(new Criteria().orOperator(
                Criteria.where("id").is(id),
                Criteria.where("par").is(id)
        )), "comments");
        mongo.updateFirst(Query.query(Criteria.where("best").is(id)), new Update().set("best", 0), "posts");
        return Map.of("ok", true);
    }

    @PostMapping("/posts/{id}/best-answer")
    public Map<String, Object> selectBest(@PathVariable int id, @RequestBody Map<String, Integer> body) {
        mongo.updateFirst(
                Query.query(Criteria.where("id").is(id)),
                new Update().set("best", body.get("commentId")),
                "posts"
        );
        return Map.of("ok", true);
    }

    @PostMapping("/posts/{id}/interact")
    public Map<String, Object> toggleInteract(@PathVariable int id, @RequestBody Map<String, Object> body) {
        int u = ((Number) body.get("u")).intValue();
        String field = "LIKE".equals(body.get("type")) ? "up" : "sv";
        Query q = Query.query(Criteria.where("id").is(id));
        Document post = mongo.findOne(q, Document.class, "posts");
        List<Integer> list = post != null ? post.getList(field, Integer.class) : List.of();

        Update update = list.contains(u) ? new Update().pull(field, u) : new Update().addToSet(field, u);
        mongo.updateFirst(q, update, "posts");
        return Map.of("ok", true);
    }

    @PostMapping("/reset")
    public Map<String, Object> resetAll() {
        GocHocPhanApplication.seedDefaultData(mongo);
        return Map.of("ok", true);
    }
}