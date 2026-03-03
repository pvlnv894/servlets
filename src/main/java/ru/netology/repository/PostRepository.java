package ru.netology.repository;

import org.springframework.stereotype.Repository;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;

import java.util.*;

@Repository
public class PostRepository {

    List<Post> posts = new ArrayList<>();
    private long nextId = 1;

    public synchronized List<Post> all() {
        return new ArrayList<>(posts);
    }

    public synchronized Optional<Post> getById(long id) {
        for (Post p: posts) {
            if (p.getId() == id) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    public synchronized Post save(Post post) {
        if (post.getId() == 0) {
            post.setId(nextId++);
            posts.add(post);
            return post;
        } else {
            for (Post p : posts) {
                if (p.getId() == post.getId()) {
                    p.setContent(post.getContent());
                    return p;
                }
            }
            throw new NotFoundException();
        }
    }

    public synchronized void removeById(long id) {
        for (int i = 0; i < posts.size(); i++) {
            if (posts.get(i).getId() == id) {
                posts.remove(i);
                return;
            }
        }
        throw new NotFoundException();
    }
}
