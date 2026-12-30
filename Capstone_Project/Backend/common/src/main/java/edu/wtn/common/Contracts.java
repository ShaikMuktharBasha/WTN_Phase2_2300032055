package edu.wtn.common;


import jakarta.validation.constraints.*;

public final class Contracts {
    private Contracts() {}

    public record Registration(
        @NotBlank @Size(max=100) String studentName,
        @NotBlank @Pattern(regexp="[A-Za-z0-9-]{4,24}") String rollNumber,
        @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(max=32) String gender,
        @Positive long departmentId,
        @Min(1) @Max(12) int semester,
        @Size(max=25) String phone,
        @Size(max=255) String address) {}

    public record StudentReference(long id,String email,long departmentId,int semester,String name) {}
    public record FacultyReference(long id,String email,long departmentId,String name) {}
    public record CourseReference(long id,String name,String code,long departmentId,int semester,int credits,Long facultyId) {}
    public record DepartmentReference(long id,String name) {}
    public record EnrollmentReference(long studentId,long courseId,boolean active) {}
    public record FacultyRegistration(@NotBlank @Size(max=100) String name,
        @NotBlank @Size(max=100) String designation,@Positive long departmentId,
        @NotBlank @Email @Size(max=254) String email) {}
    public record AccountProvision(@NotBlank @Email String email,@NotBlank @Size(min=10,max=72) String password) {}
    public record Event(String id,String type,String email,long studentId,long courseId,String message) {}
}
