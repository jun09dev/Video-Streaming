package com.example.service.repository;

import com.example.service.entity.Song;
import com.example.service.entity.Subscription;
import com.example.service.entity.User;
import com.example.service.enums.Visibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    Optional<Song> findByFileName(String fileName);


    @Query("""
    SELECT s
    FROM Song s
    JOIN FETCH s.user
    WHERE s.visibility = :visibility
""")
    List<Song> findAllWithUser(
            @Param("visibility") Visibility visibility
    );

    @Query("SELECT s FROM Song s JOIN FETCH s.user WHERE s.user.id = :userId")
    List<Song> findByUserIdWithUser(Long userId);

    // 🔥 SỬA: Đổi :userId thành :uuid cho khớp với tên khai báo trong @Param("uuid")
    @Query("SELECT s FROM Song s JOIN FETCH s.user WHERE s.user.uuid = :uuid")
    List<Song> findByUserId(@Param("uuid") UUID uuid);

    @Modifying
    @Query("UPDATE Song s SET s.views = s.views + :count WHERE s.id = :id")
    void incrementView(@Param("id") Long id, @Param("count") int count);


    Optional<Song> findByUuid(UUID uuid);
}