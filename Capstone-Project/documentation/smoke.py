import argparse
import csv
import datetime
import json
import os
import time
import urllib.error
import urllib.request
import uuid


def arguments():
    parser = argparse.ArgumentParser(description="Verify the capstone through the gateway.")
    parser.add_argument("--gateway", default="http://localhost:8080")
    parser.add_argument("--admin-email", default=os.getenv("DEMO_ADMIN_EMAIL", "admin@talentnext.test"))
    parser.add_argument("--result-file", help="Save the created record IDs and emails for a persistence check")
    return parser.parse_args()


def main():
    args = arguments()
    password = os.environ["DEMO_PASSWORD"]
    suffix = uuid.uuid4().hex[:8].upper()

    def request(method, route, expected=200, body=None, token=None):
        headers = {"X-Portal-Request": "same-origin", "X-Portal-Client": "cli"}
        if body is not None:
            headers["Content-Type"] = "application/json"
        if token:
            headers["Authorization"] = "Bearer " + token
        data = json.dumps(body).encode() if body is not None else None
        req = urllib.request.Request(args.gateway + "/api" + route, data=data, headers=headers, method=method)
        try:
            response = urllib.request.urlopen(req, timeout=15)
        except urllib.error.HTTPError as failure:
            response = failure
        with response:
            text = response.read().decode()
            if response.status != expected:
                raise AssertionError(f"{method} {route}: expected {expected}, got {response.status} {text}")
            if text and "json" in response.headers.get("Content-Type", ""):
                return json.loads(text)
            return text

    def login(email):
        return request("POST", "/auth/login", body={"email": email, "password": password})["token"]

    request("GET", "/students", 401)
    admin = login(args.admin_email)
    department = request("POST", "/departments", 201, {"code": "D" + suffix, "name": "Computing " + suffix}, admin)
    faculty_email = f"instructor-{suffix.lower()}@talentnext.test"
    faculty = request("POST", "/faculty", 201, {
        "name": "Asha Patel", "designation": "Lecturer", "departmentId": department["id"],
        "email": faculty_email, "password": password,
    }, admin)
    course_data = {
        "name": "Applied Computing " + suffix, "code": "C" + suffix, "credits": 4, "semester": 1,
        "capacity": 2, "departmentId": department["id"], "available": True,
    }
    course = request("POST", "/courses", 201, course_data, admin)
    course_id = course["id"]
    request("PUT", f"/courses/{course_id}", body={**course_data, "facultyId": faculty["id"]}, token=admin)
    assert any(item["id"] == course_id for item in request("GET", "/students/catalogue", token=admin))
    print("PASS admin login, department and course creation, faculty provisioning, assignment and Feign catalogue", flush=True)

    student_email = f"student-{suffix.lower()}@talentnext.test"
    signup = {
        "profile": {
            "studentName": "Diya Rao", "rollNumber": "R-" + suffix, "email": student_email,
            "gender": "Female", "departmentId": department["id"], "semester": 1,
            "phone": "555-0100", "address": "12 Campus Road",
        },
        "password": password,
    }
    request("POST", "/auth/register", 400, {**signup, "role": "ADMIN"})
    request("POST", "/auth/register", 201, signup)
    student = login(student_email)
    profile = request("GET", "/students/me", token=student)
    student_id = profile["id"]
    request("GET", "/students", 403, token=student)
    request("GET", "/students/1", 403, token=student)
    assert any(item["id"] == course_id for item in request("GET", "/courses/eligible", token=student))
    request("POST", f"/enrollments/{course_id}", 201, token=student)
    request("POST", f"/enrollments/{course_id}", 409, token=student)
    faculty_token = login(faculty_email)
    assert any(item["id"] == student_id for item in request("GET", f"/courses/{course_id}/students", token=faculty_token))
    print("PASS student registration, ownership, role checks, eligibility, duplicate rejection and faculty roster", flush=True)

    yesterday = datetime.date.today() - datetime.timedelta(days=1)
    for date, status in [(yesterday, "ABSENT"), (datetime.date.today(), "LATE")]:
        request("POST", "/attendance", 201, {
            "studentId": student_id, "courseId": course_id, "sessionDate": date.isoformat(), "status": status,
        }, faculty_token)
    entry = {"studentId": student_id, "courseId": course_id, "internalMarks": 34, "externalMarks": 51}
    request("POST", "/marks", 403, entry, student)
    request("POST", "/marks", 400, {**entry, "internalMarks": 41}, faculty_token)
    result = request("POST", "/marks", 201, entry, faculty_token)
    assert request("GET", "/results/me", token=student)["semesters"] == []
    request("POST", "/results/" + str(result["id"]) + "/publish", token=faculty_token)
    assert request("GET", "/attendance/me", token=student)["overall"]["percentage"] == 50.0
    transcript = request("GET", "/results/me", token=student)
    assert transcript["cgpa"] == 9.0 and transcript["semesters"][0]["results"][0]["total"] == 85
    report = request("GET", "/reports/me.csv", token=student)
    assert next(csv.DictReader(report.splitlines()))["course"] == course_data["code"]
    print("PASS attendance, marks validation, unpublished result protection, publication, GPA and CSV report", flush=True)

    event_types = {"STUDENT_REGISTERED", "ENROLLED", "LOW_ATTENDANCE", "RESULT_PUBLISHED"}
    for _ in range(40):
        notifications = request("GET", "/notifications", token=student)
        if event_types.issubset({row["type"] for row in notifications}):
            break
        time.sleep(1)
    else:
        raise AssertionError("Kafka notification deadline exceeded: " + str(notifications))
    notification = next(row for row in notifications if row["type"] == "RESULT_PUBLISHED")
    request("PUT", f"/notifications/{notification['id']}/read", 204, token=student)
    assert any(row["id"] == notification["id"] and row["seen"] for row in request("GET", "/notifications", token=student))
    print("PASS registration, enrollment, low attendance and publication Kafka events and read receipt", flush=True)

    if args.result_file:
        with open(args.result_file, "w", encoding="utf-8") as output:
            json.dump({"studentEmail": student_email, "studentId": student_id, "courseId": course_id, "resultId": result["id"]}, output)


if __name__ == "__main__":
    main()
