package com.re.ex.repository;

import com.re.ex.entity.StudentToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentTokenRepository extends JpaRepository<StudentToken, Long> {
    Optional<StudentToken> findByTokenString(String tokenString);

    @Query("""
        select st from StudentToken st inner join st.student s
        where s.id = :studentId and (st.revoked = false or st.expired = false)
    """)
    List<StudentToken> findAllActiveTokensByStudent(Long studentId);
}
