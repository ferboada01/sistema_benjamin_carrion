package ec.edu.benjamincarrion.students.infrastructure.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentJpaRepository extends JpaRepository<StudentEntity, UUID> {

    @Query("""
            select s from StudentEntity s
            where ((:archived = true and s.archivedAt is not null)
                or (:archived = false and s.archivedAt is null))
              and (lower(s.identificationValue) like lower(:termPattern)
                  or lower(s.firstName) like lower(:termPattern)
                  or lower(s.lastName) like lower(:termPattern))
            order by s.lastName, s.firstName
            """)
    List<StudentEntity> search(@Param("termPattern") String termPattern,
                               @Param("archived") boolean archived,
                               Pageable pageable);

    Optional<StudentEntity> findByIdentificationTypeAndIdentificationCountryAndIdentificationValue(
            String identificationType, String identificationCountry, String identificationValue);
}
