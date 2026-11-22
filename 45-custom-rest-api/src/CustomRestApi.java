// 45-CustomRestApi.java
// Author: Furkan Yavuz Genç
// Description: A custom REST API for managing students using Java HttpServer.

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class CustomRestApi {

    private static final int PORT = 8080;

    private static final String API_PATH = "/api/students";

    private static final Gson gson = new Gson();

    private static final ConcurrentHashMap<Integer, Student> students =
            new ConcurrentHashMap<>();

    private static final AtomicInteger nextId = new AtomicInteger(1);

    public static void main(String[] args) {

        try {

            HttpServer server = HttpServer.create(
                    new InetSocketAddress(PORT),
                    0
            );

            server.createContext(API_PATH, CustomRestApi::handleRequest);

            server.setExecutor(Executors.newFixedThreadPool(10));

            Runtime.getRuntime().addShutdownHook(
                    new Thread(server::stop)
            );

            server.start();

            System.out.println("====================================");
            System.out.println("          CUSTOM REST API");
            System.out.println("====================================");
            System.out.println("Server started successfully!");
            System.out.println("Base URL: http://localhost:" + PORT);
            System.out.println("Students: http://localhost:" + PORT + API_PATH);
            System.out.println("====================================");

        } catch (IOException e) {

            System.out.println("Server startup error: " + e.getMessage());
        }
    }

    // Handle incoming HTTP requests
    private static void handleRequest(HttpExchange exchange)
            throws IOException {

        try {

            String method = exchange.getRequestMethod();

            String path = exchange.getRequestURI().getPath();

            String resource = path.substring(API_PATH.length());

            if (resource.isEmpty() || resource.equals("/")) {

                handleCollectionRequest(exchange, method);

            } else if (resource.matches("/\\d+")) {

                int id = Integer.parseInt(resource.substring(1));

                handleStudentRequest(exchange, method, id);

            } else {

                sendError(exchange, 404, "Endpoint not found.");
            }

        } catch (JsonParseException e) {

            sendError(exchange, 400, "Invalid JSON format.");

        } catch (Exception e) {

            System.err.println("Request error: " + e.getMessage());

            sendError(exchange, 500, "Internal server error.");

        } finally {

            exchange.close();
        }
    }

    // Handle requests for the student collection
    private static void handleCollectionRequest(
            HttpExchange exchange,
            String method) throws IOException {

        switch (method) {

            case "GET":
                getAllStudents(exchange);
                break;

            case "POST":
                createStudent(exchange);
                break;

            default:
                sendMethodNotAllowed(exchange, "GET, POST");
        }
    }

    // Handle requests for a specific student
    private static void handleStudentRequest(
            HttpExchange exchange,
            String method,
            int id) throws IOException {

        switch (method) {

            case "GET":
                getStudent(exchange, id);
                break;

            case "PUT":
                updateStudent(exchange, id);
                break;

            case "DELETE":
                deleteStudent(exchange, id);
                break;

            default:
                sendMethodNotAllowed(exchange, "GET, PUT, DELETE");
        }
    }

    // Retrieve all students
    private static void getAllStudents(HttpExchange exchange)
            throws IOException {

        List<Student> studentList = students.values()
                .stream()
                .sorted(Comparator.comparingInt(Student::getId))
                .toList();

        sendJson(exchange, 200, studentList);
    }

    // Retrieve a student by ID
    private static void getStudent(
            HttpExchange exchange,
            int id) throws IOException {

        Student student = students.get(id);

        if (student == null) {

            sendError(exchange, 404, "Student not found.");

            return;
        }

        sendJson(exchange, 200, student);
    }

    // Create a new student
    private static void createStudent(HttpExchange exchange)
            throws IOException {

        JsonObject json = readJsonBody(exchange);

        if (json == null) {
            sendError(exchange, 400, "Request body is required.");
            return;
        }

        StudentData data = parseStudentData(json);

        if (!isValidStudent(data)) {
            sendError(exchange, 400, "Invalid student information.");
            return;
        }

        int id = nextId.getAndIncrement();

        Student student = new Student(
                id,
                data.name,
                data.age,
                data.department,
                data.email
        );

        students.put(id, student);

        sendJson(exchange, 201, student);
    }

    // Update an existing student
    private static void updateStudent(
            HttpExchange exchange,
            int id) throws IOException {

        if (!students.containsKey(id)) {

            sendError(exchange, 404, "Student not found.");

            return;
        }

        JsonObject json = readJsonBody(exchange);

        if (json == null) {
            sendError(exchange, 400, "Request body is required.");
            return;
        }

        StudentData data = parseStudentData(json);

        if (!isValidStudent(data)) {

            sendError(exchange, 400, "Invalid student information.");

            return;
        }

        Student updatedStudent = new Student(
                id,
                data.name,
                data.age,
                data.department,
                data.email
        );

        students.put(id, updatedStudent);

        sendJson(exchange, 200, updatedStudent);
    }

    // Delete a student
    private static void deleteStudent(
            HttpExchange exchange,
            int id) throws IOException {

        Student removedStudent = students.remove(id);

        if (removedStudent == null) {

            sendError(exchange, 404, "Student not found.");

            return;
        }

        sendJson(exchange, 200, createMessage(
                "Student deleted successfully."
        ));
    }

    // Read JSON request body
    private static JsonObject readJsonBody(HttpExchange exchange)
            throws IOException {

        try (InputStream input = exchange.getRequestBody()) {

            byte[] body = input.readAllBytes();

            if (body.length == 0) {
                return null;
            }

            return JsonParser.parseString(
                    new String(body, StandardCharsets.UTF_8)
            ).getAsJsonObject();
        }
    }

    // Parse student information from JSON
    private static StudentData parseStudentData(JsonObject json) {

        String name = getString(json, "name");

        int age = getInteger(json, "age");

        String department = getString(json, "department");

        String email = getString(json, "email");

        return new StudentData(
                name,
                age,
                department,
                email
        );
    }

    // Get a string value from JSON
    private static String getString(JsonObject json, String key) {

        if (!json.has(key) || json.get(key).isJsonNull()) {
            return "";
        }

        if (!json.get(key).isJsonPrimitive()
                || !json.getAsJsonPrimitive(key).isString()) {
            return "";
        }

        return json.get(key).getAsString().trim();
    }

    // Get an integer value from JSON
    private static int getInteger(JsonObject json, String key) {

        if (!json.has(key) || json.get(key).isJsonNull()) {
            return -1;
        }

        try {

            if (!json.get(key).isJsonPrimitive()
                    || !json.getAsJsonPrimitive(key).isNumber()) {
                return -1;
            }

            return json.get(key).getAsInt();

        } catch (NumberFormatException e) {

            return -1;
        }
    }

    // Validate student information
    private static boolean isValidStudent(StudentData data) {

        return data.name != null
                && !data.name.isBlank()
                && data.age >= 1
                && data.age <= 120
                && data.department != null
                && !data.department.isBlank()
                && data.email != null
                && data.email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        );
    }

    // Create a simple JSON message
    private static JsonObject createMessage(String message) {

        JsonObject json = new JsonObject();

        json.addProperty("message", message);

        return json;
    }

    // Send a JSON response
    private static void sendJson(
            HttpExchange exchange,
            int statusCode,
            Object data) throws IOException {

        String response = gson.toJson(data);

        byte[] responseBytes =
                response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(
                statusCode,
                responseBytes.length
        );

        try (OutputStream output = exchange.getResponseBody()) {

            output.write(responseBytes);
        }
    }

    // Send an error response
    private static void sendError(
            HttpExchange exchange,
            int statusCode,
            String message) throws IOException {

        sendJson(
                exchange,
                statusCode,
                createMessage(message)
        );
    }

    // Send HTTP 405 response
    private static void sendMethodNotAllowed(
            HttpExchange exchange,
            String allowedMethods) throws IOException {

        exchange.getResponseHeaders().set(
                "Allow",
                allowedMethods
        );

        sendError(
                exchange,
                405,
                "HTTP method not allowed."
        );
    }

    // Student model class
    static class Student {

        private final int id;
        private final String name;
        private final int age;
        private final String department;
        private final String email;

        public Student(
                int id,
                String name,
                int age,
                String department,
                String email) {

            this.id = id;
            this.name = name;
            this.age = age;
            this.department = department;
            this.email = email;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }

        public String getDepartment() {
            return department;
        }

        public String getEmail() {
            return email;
        }
    }

    // Temporary student data class
    static class StudentData {

        private final String name;
        private final int age;
        private final String department;
        private final String email;

        public StudentData(
                String name,
                int age,
                String department,
                String email) {

            this.name = name;
            this.age = age;
            this.department = department;
            this.email = email;
        }
    }
}