package ru.netology.servlet;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.netology.controller.PostController;
import ru.netology.repository.PostRepository;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class MainServlet extends HttpServlet {

  private PostController controller;

  private static final String METHOD_GET = "GET";
  private static final String METHOD_POST = "POST";
  private static final String METHOD_DELETE = "DELETE";

  private static final String PATH_POSTS = "/api/posts";
  private static final String PATH_POST_ID = PATH_POSTS + "/\\d+";

  @Override
  public void init() {
    final var context = new AnnotationConfigApplicationContext("ru.netology");

    final var repository = context.getBean("postRepository");
    final var service = context.getBean("postService");
    controller = context.getBean(PostController.class);
  }

  @Override
  protected void service(HttpServletRequest req, HttpServletResponse resp) {
    // если деплоились в root context, то достаточно этого
    try {
      final var method = req.getMethod();
      // primitive routing
      if (method.equals(METHOD_GET)) {
        handleGet(req,resp);
        return;
      }
      if (method.equals(METHOD_POST)) {
        handlePost(req,resp);
        return;
      }
      if (method.equals(METHOD_DELETE)) {
        handleDelete(req,resp);
        return;
      }
      resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
    } catch (Exception e) {
      e.printStackTrace();
      resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
  }

  private void handleGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    final var path = req.getRequestURI();

    if (path.equals(PATH_POSTS)) {
      controller.all(resp);
      return;
    }

    if (path.matches(PATH_POST_ID)) {
      final var id = extractId(path);
      controller.getById(id, resp);
      return;
    }

    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
  }

  private void handlePost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    final var path = req.getRequestURI();

    if (path.equals(PATH_POSTS)) {
      controller.save(req.getReader(), resp);
      return;
    }

    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
  }

  private void handleDelete(HttpServletRequest req, HttpServletResponse resp) {
      final var path = req.getRequestURI();

      if (path.matches(PATH_POST_ID)) {
        final var id = extractId(path);
        controller.removeById(id, resp);
        return;
      }

      resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
  }

  private long extractId(String path) {
    return Long.parseLong(path.substring(path.lastIndexOf("/") + 1));
  }
}

