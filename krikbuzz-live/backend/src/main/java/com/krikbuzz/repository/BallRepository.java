package com.krikbuzz.repository;
import com.krikbuzz.entity.Ball;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface BallRepository extends JpaRepository<Ball, Long> {
    List<Ball> findByMatchIdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(String matchId, long since);
    Optional<Ball> findTopByMatchIdOrderBySequenceNumberDesc(String matchId);
}
