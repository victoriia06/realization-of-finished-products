package ru.lab.finishedgoods.web;

public record Response(int status, String body, String location) {
    public Response(int status, String body) {
        this(status, body, "");
    }

    public static Response redirect(String location) {
        return new Response(303, "", location);
    }
}
