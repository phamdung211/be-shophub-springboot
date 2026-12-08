package com.shophub.model;

/**
 * Lớp generic ApiResponse bọc kết quả trả về của các RESTful API.
 * Chuẩn hóa format giao tiếp giữa Spring Boot Backend và Frontend ShopHub:
 * - Thành công: status = 0, message = null, data = payload, description = null
 * - Lỗi đã xử lý: status = 1 (HTTP 200), message = mã lỗi, data = null,
 * description = mô tả lỗi
 * - Lỗi hệ thống / timeout: status = mã lỗi riêng, message = mã lỗi, data =
 * null, description = mô tả lỗi
 *
 * @param <T> Kiểu dữ liệu chứa trong payload (Product, List<Product>, User,
 *            etc.)
 */
public class ApiResponse<T> {

    public static final int STATUS_SUCCESS = 0;
    public static final int STATUS_ERROR = 1;

    private int status;
    private String message;
    private T data;
    private String description;

    public ApiResponse() {
    }

    public ApiResponse(int status, String message, T data, String description) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.description = description;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(STATUS_SUCCESS, null, data, null);
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(STATUS_SUCCESS, message, data, null);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(STATUS_ERROR, message, null, null);
    }

    public static <T> ApiResponse<T> error(String message, String description) {
        return new ApiResponse<>(STATUS_ERROR, message, null, description);
    }

    public static <T> ApiResponse<T> error(int status, String message, String description) {
        return new ApiResponse<>(status, message, null, description);
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "{" +
                "status=" + status +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", description='" + description + '\'' +
                '}';
    }
}
