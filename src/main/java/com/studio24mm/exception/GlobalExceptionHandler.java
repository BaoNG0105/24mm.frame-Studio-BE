package com.studio24mm.exception;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;

import static com.studio24mm.security.ApiSecurityErrorHandler.ERROR_CODE_HEADER;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            Exception exception, @Nullable Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String reason = exception instanceof ResponseStatusException response ? response.getReason() : null;
        ErrorDescription description = switch (status.value()) {
            case 400 -> new ErrorDescription("INVALID_REQUEST", "Dữ liệu không hợp lệ", badRequestDetail(exception));
            case 401 -> new ErrorDescription("INVALID_CREDENTIALS", "Đăng nhập thất bại",
                    "Thông tin đăng nhập không hợp lệ hoặc tài khoản đã bị vô hiệu hóa.");
            case 404 -> "Studio service not found.".equals(reason)
                    ? new ErrorDescription("SERVICE_NOT_FOUND", "Không tìm thấy dịch vụ",
                            "Không tìm thấy dịch vụ hoặc dịch vụ đang bị ẩn.")
                    : new ErrorDescription("NOT_FOUND", "Không tìm thấy",
                            "Không tìm thấy tài khoản hoặc tài nguyên được yêu cầu.");
            case 409 -> new ErrorDescription("ACCOUNT_ALREADY_EXISTS", "Thông tin đã được sử dụng",
                    "Email hoặc số điện thoại đã được sử dụng.");
            case 413 -> new ErrorDescription("FILE_TOO_LARGE", "Tệp vượt quá giới hạn dung lượng",
                    "Mỗi ảnh tối đa 5 MB và toàn bộ dữ liệu tải lên tối đa 16 MB.");
            case 415 -> new ErrorDescription("UNSUPPORTED_MEDIA_TYPE", "Định dạng yêu cầu không được hỗ trợ",
                    "Kiểm tra Content-Type của yêu cầu và từng phần dữ liệu.");
            case 502 -> switch (reason) {
                case "Service upload failed." -> new ErrorDescription("SERVICE_IMAGE_UPLOAD_FAILED", "Tải ảnh thất bại",
                        "Không thể tải ảnh dịch vụ lên Cloudinary. Vui lòng thử lại sau.");
                case "Avatar deletion failed." -> new ErrorDescription("AVATAR_DELETE_FAILED", "Xóa ảnh thất bại",
                        "Không thể xóa ảnh đại diện trên Cloudinary. Vui lòng thử lại sau.");
                case null, default -> new ErrorDescription("AVATAR_UPLOAD_FAILED", "Tải ảnh thất bại",
                        "Không thể tải ảnh đại diện lên Cloudinary. Vui lòng thử lại sau.");
            };
            case 503 -> "Service storage is not configured.".equals(reason)
                    ? new ErrorDescription("SERVICE_IMAGE_STORAGE_UNAVAILABLE", "Dịch vụ lưu ảnh chưa sẵn sàng",
                            "Máy chủ chưa cấu hình nơi lưu ảnh dịch vụ.")
                    : new ErrorDescription("AVATAR_STORAGE_UNAVAILABLE", "Dịch vụ lưu ảnh chưa sẵn sàng",
                            "Máy chủ chưa cấu hình dịch vụ lưu ảnh đại diện.");
            default -> new ErrorDescription("HTTP_" + status.value(), "Yêu cầu thất bại",
                    "Không thể xử lý yêu cầu này.");
        };

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, description.detail());
        problem.setTitle(description.title());
        problem.setProperty("code", description.code());
        if (exception instanceof MethodArgumentNotValidException invalid) {
            var fieldErrors = invalid.getBindingResult().getFieldErrors().stream()
                    .map(error -> Map.of("field", error.getField(), "message", fieldMessage(error)))
                    .toList();
            problem.setProperty("fieldErrors", fieldErrors);
        }

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        responseHeaders.set(ERROR_CODE_HEADER, description.code());
        responseHeaders.setContentType(MediaType.APPLICATION_PROBLEM_JSON);
        return super.handleExceptionInternal(exception, problem, responseHeaders, status, request);
    }

    private static String badRequestDetail(Exception exception) {
        return switch (exception) {
            case HttpMessageNotReadableException ignored -> "Nội dung JSON bị thiếu hoặc sai định dạng.";
            case MethodArgumentTypeMismatchException mismatch ->
                    "Tham số " + mismatch.getName() + " không đúng định dạng.";
            case HandlerMethodValidationException ignored -> "Tham số yêu cầu nằm ngoài giới hạn cho phép.";
            case MissingServletRequestPartException missing -> "files".equals(missing.getRequestPartName())
                    ? "Cần gửi từ 1 đến 3 ảnh dịch vụ trong trường files."
                    : "Thiếu trường " + missing.getRequestPartName() + " trong dữ liệu tải lên.";
            case ResponseStatusException response -> switch (response.getReason()) {
                case "Invalid email address." -> "Email không hợp lệ.";
                case "Invalid phone number." -> "Số điện thoại không hợp lệ.";
                case "Minimum price exceeds maximum price." -> "Giá tối thiểu không được lớn hơn giá tối đa.";
                case "Avatar file is empty." -> "Tệp ảnh đại diện rỗng.";
                case "Unsupported avatar image format." -> "Ảnh đại diện phải có định dạng JPEG, PNG hoặc WebP.";
                case "Service file is empty." -> "Tệp ảnh dịch vụ rỗng.";
                case "Unsupported service image format." -> "Ảnh dịch vụ phải có định dạng JPEG, PNG hoặc WebP.";
                case "Service requires one to three images." -> "Cần gửi từ 1 đến 3 ảnh dịch vụ trong trường files.";
                case null, default -> "Dữ liệu yêu cầu không hợp lệ.";
            };
            default -> "Kiểm tra lại các trường trong dữ liệu yêu cầu.";
        };
    }

    private static String fieldMessage(FieldError error) {
        return switch (error.getCode()) {
            case "NotBlank", "NotNull" -> "Trường này là bắt buộc.";
            case "Size" -> "Độ dài vượt giới hạn cho phép.";
            case "Email" -> "Email không đúng định dạng.";
            case "Past" -> "Ngày phải nằm trong quá khứ.";
            case "URL" -> "URL phải hợp lệ và dùng HTTP hoặc HTTPS.";
            case "Positive" -> "Giá trị phải lớn hơn 0.";
            case "PositiveOrZero" -> "Giá trị phải lớn hơn hoặc bằng 0.";
            case "Pattern" -> "password".equals(error.getField())
                    ? "Mật khẩu cần ít nhất một chữ hoa, một chữ số và một ký tự đặc biệt."
                    : "Giá trị không đúng định dạng.";
            case null, default -> "Giá trị không hợp lệ.";
        };
    }

    private record ErrorDescription(String code, String title, String detail) {
    }
}
