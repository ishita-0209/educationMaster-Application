package EdTech.Course.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import EdTech.Course.dto.CourseDto;
import EdTech.Course.dto.ResponseMessage;
import EdTech.Course.model.Course;
import EdTech.Course.model.CourseMaterial;
import EdTech.Course.model.Enrollment;
import EdTech.Course.service.CourseService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class courseController {

	private final CourseService courseService;

	@PostMapping("course/{courseId}/register/{userId}")
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseMessage registerForCourse(@PathVariable Long courseId, @PathVariable Long userId) {
		courseService.createEnrollmentForCourse(courseId, userId);
		return new ResponseMessage("Student Enrolled Successfully");
	}

	@GetMapping
	public List<Course> getAllCourses() {
		return courseService.getAllCourses();
	}

	@GetMapping("/{id}")
	public Course getCourseById(@PathVariable Long id) {
		return courseService.getCourseById(id);
	}

	@GetMapping("/{id}/enrollments")
	public java.util.List<Enrollment> getEnrollments(@PathVariable Long id) {
		return courseService.getEnrollmentsForCourse(id);
	}

	@GetMapping("/name/")
	public Course getCourseByName(@RequestParam("name") String name) {
		return courseService.getCourseByName(name);
	}

	@GetMapping("/courseMaterial/")
	public List<CourseMaterial> getCourseMaterialByCourseId(@RequestParam("id") Long id) {
		return courseService.getCourseMaterialByCourseId(id);
	}

	@GetMapping("/instructor/")
	public Course getCourseByInstructor(@RequestParam("instructor") String instructor) {
		return courseService.getCourseByInstructor(instructor);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseMessage createCourse(@RequestBody CourseDto courseDto) {
		courseService.createCourse(courseDto);
		return new ResponseMessage("Course Added Successfully");
	}

	@PutMapping("/{id}")
	public ResponseMessage updateCourse(@PathVariable Long id, @RequestBody CourseDto updatedCourseDto) {
		courseService.updateCourse(id, updatedCourseDto);
		return new ResponseMessage("Course Updated Successfully");
	}

	@DeleteMapping("/{id}")
	public ResponseMessage deleteCourse(@PathVariable Long id) {
		courseService.deleteCourse(id);
		return new ResponseMessage("Course Deleted Successfully");
	}

}
