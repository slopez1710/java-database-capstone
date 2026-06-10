package com.project.back_end.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.back_end.models.Doctor;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Doctor findByEmail(String email);

    // Search by name (case-insensitive)
    List<Doctor> findByNameContainingIgnoreCase(String name);

    // Search by specialty (case-insensitive)
    List<Doctor> findBySpecialtyIgnoreCase(String specialty);

    // Search by name + specialty (case-insensitive)
    List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(String name, String specialty);

    // Custom LIKE search (case-sensitive)
    @Query("SELECT d FROM Doctor d WHERE d.name LIKE CONCAT('%', :name, '%')")
    List<Doctor> findByNameLike(@Param("name") String name);

    // Custom query for name + specialty (used in AppService)
    @Query("""
        SELECT d FROM Doctor d
        WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))
        AND LOWER(d.specialty) = LOWER(:specialty)
    """)
    List<Doctor> filterByNameAndSpecialty(@Param("name") String name,
                                          @Param("specialty") String specialty);
   //filter by name
      @Query("""
SELECT d FROM Doctor d
WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))
""")
List<Doctor> filterByName(@Param("name") String name);
@Query("""
SELECT d FROM Doctor d
WHERE LOWER(d.specialty) = LOWER(:specialty)
""")
List<Doctor> filterBySpecialty(@Param("specialty") String specialty);
@Query("SELECT d FROM Doctor d")
List<Doctor> filterByAvailableTime(@Param("time") String time);

}
