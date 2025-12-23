package EdTech.Course.service;

import java.time.LocalDate;
import org.springframework.transaction.annotation.Transactional;
import EdTech.Course.repository.EnrollmentRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

import EdTech.Course.Feign.PaymentService;
import EdTech.Course.Feign.UserService;
import EdTech.Course.dto.CourseDto;
import EdTech.Course.dto.Payment;
import EdTech.Course.dto.PaymentRequest;
import EdTech.Course.dto.ResponseMessage;
import EdTech.Course.dto.UserDTO;
import EdTech.Course.model.Course;
import EdTech.Course.model.CourseMaterial;
import EdTech.Course.model.Enrollment;
import EdTech.Course.repository.CourseRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CourseService {
	private final CourseRepository courseRepository;
	private final EnrollmentRepository enrollmentRepository;
	private final UserService userClient;
	private final PaymentService paymentClient;

	@Transactional(readOnly = true)
	public List<Course> getAllCourses() {
		return courseRepository.findAll();
	}

	@Transactional(readOnly = true)
	public Course getCourseById(Long id) {
		Course course = courseRepository.findById(id).orElse(null);
		// if (course != null) {
		// 	List<Enrollment> enrollments = enrollmentRepository.findByCourseId(id);
		// 	// always return a list (possibly empty) for enrollments
		// 	course.setEnrollment(enrollments == null ? new java.util.ArrayList<>() : enrollments);
		// 	// ensure courseMaterial is initialized as a list (possibly empty)
		// 	if (course.getCourseMaterial() == null) {
		// 		course.setCourseMaterial(new java.util.ArrayList<>());
		// 	} else {
		// 		course.getCourseMaterial().size();
		// 	}
		// }
		return course;
	}

	public Course getCourseByName(String name) {
		return courseRepository.findByName(name);
	}

	public List<CourseMaterial> getCourseMaterialByCourseId(Long id) {
		Course course = getCourseById(id);
		return course.getCourseMaterial();
	}

	public Course getCourseByInstructor(String instructor) {
		return courseRepository.findByInstructor(instructor);
	}

	@Transactional
	public void createCourse(CourseDto courseDto) {
		Course course = Course.builder()
				.name(courseDto.getName())
				.description(courseDto.getDescription())
				.instructor(courseDto.getInstructor())
				.amount(courseDto.getAmount())
				.courseMaterial(new ArrayList<>())
				.enrollment(new ArrayList<>())
				.build();

		// attach incoming course materials (if any) and set owning side
		if (courseDto.getCourseMaterial() != null) {
			for (CourseMaterial cm : courseDto.getCourseMaterial()) {
				cm.setCourse(course);
				course.getCourseMaterial().add(cm);
			}
		}

		// attach incoming enrollments (if any) and set owning side
		if (courseDto.getEnrollments() != null) {
			for (Enrollment e : courseDto.getEnrollments()) {
				e.setCourse(course);
				course.getEnrollment().add(e);
			}
		}

		courseRepository.save(course);
	}

	@Transactional
	public void updateCourse(Long id, CourseDto updatedCourseDto) {
		Course course = getCourseById(id);
		course.setName(updatedCourseDto.getName());
		course.setDescription(updatedCourseDto.getDescription());
		course.setInstructor(updatedCourseDto.getInstructor());
		course.setAmount(updatedCourseDto.getAmount());

		// ensure collection instances exist
		if (course.getCourseMaterial() == null) {
			course.setCourseMaterial(new ArrayList<>());
		}
		// clear existing and re-attach incoming materials (set owning side)
		course.getCourseMaterial().clear();
		if (updatedCourseDto.getCourseMaterial() != null) {
			for (CourseMaterial cm : updatedCourseDto.getCourseMaterial()) {
				cm.setCourse(course);
				course.getCourseMaterial().add(cm);
			}
		}

		if (course.getEnrollment() == null) {
			course.setEnrollment(new ArrayList<>());
		}
		course.getEnrollment().clear();
		if (updatedCourseDto.getEnrollments() != null) {
			for (Enrollment e : updatedCourseDto.getEnrollments()) {
				e.setCourse(course);
				course.getEnrollment().add(e);
			}
		}

		courseRepository.save(course);
	}

	@Transactional
	public void deleteCourse(Long id) {
		courseRepository.deleteById(id);
	}

	@CircuitBreaker(name = "userServiceCB", fallbackMethod = "userFallback")
	public UserDTO getUserFromUserService(Long userId) {
		return userClient.getUserById(userId);
	}

	@CircuitBreaker(name = "paymentServiceCB", fallbackMethod = "paymentFallback")
	public Payment createPaymentInPaymentService(PaymentRequest request) {
		return paymentClient.createPayment(request);
	}

	@Transactional
	public ResponseMessage createEnrollmentForCourse(Long courseId, Long userId) {
		try {
			UserDTO user = getUserFromUserService(userId);
			if (user == null) {
				return new ResponseMessage("User does not exist");
			}

			// fetch managed Course entity to ensure correct FK handling
			Course course = courseRepository.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));

			Enrollment enrollment = new Enrollment();
			enrollment.setUserId(userId);
			// set owning side so JPA links the enrollment to the course
			enrollment.setCourse(course);

			// explicitly save enrollment so it's persisted and queryable
			Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

			// add to the existing collection instance (do NOT replace the collection reference)
			if (course.getEnrollment() == null) {
				course.setEnrollment(new java.util.ArrayList<>());
			}
			course.getEnrollment().add(savedEnrollment);

			// persist course if necessary (entity is managed; this is safe)
			courseRepository.save(course);

			PaymentRequest paymentReq = PaymentRequest.builder()
					.userId(userId)
					.courseId(courseId)
					.amount(1000L)
					.date(LocalDate.now().toString())
					.build();

			createPaymentInPaymentService(paymentReq);

			return new ResponseMessage("Enrollment & Payment Successful");
		} catch (Exception ex) {
			return new ResponseMessage("Enrollment failed: " + ex.getMessage());
		}
	}

    // ------------ FALLBACKS ---------------- //

    public UserDTO userFallback(Long userId, Throwable t) {
        System.out.println("USER-SERVICE DOWN: " + t.getMessage());
        return null;
    }

    public Payment paymentFallback(PaymentRequest req, Throwable t) {
        System.out.println("PAYMENT-SERVICE DOWN: " + t.getMessage());
        return null;
    }

	public List<Enrollment> getEnrollmentsForCourse(Long courseId) {
		return enrollmentRepository.findByCourseId(courseId);
	}

}
