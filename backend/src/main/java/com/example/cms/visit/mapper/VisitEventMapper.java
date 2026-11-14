package com.example.cms.visit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.cms.visit.entity.VisitDaily;
import com.example.cms.visit.entity.VisitEvent;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface VisitEventMapper extends BaseMapper<VisitEvent> {

    @Insert("""
            <script>
            INSERT INTO visit_event (event_type, page_path, visitor_key, device_type, referer_host, is_bot, created_at)
            VALUES
            <foreach collection="list" item="e" separator=",">
              (#{e.eventType}, #{e.pagePath}, #{e.visitorKey}, #{e.deviceType}, #{e.refererHost}, #{e.isBot}, #{e.createdAt})
            </foreach>
            </script>
            """)
    int insertBatch(@Param("list") List<VisitEvent> events);

    /** 按页面聚合某一天（UTC 时间区间由调用方换算好）。 */
    @Select("""
            SELECT page_path AS pagePath, COUNT(*) AS pv, COUNT(DISTINCT visitor_key) AS uv
            FROM visit_event
            WHERE is_bot = 0 AND created_at >= #{start} AND created_at < #{end}
            GROUP BY page_path
            """)
    List<VisitDaily> aggregatePages(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /** 全站 UV：同一 visitor_key 当天多页面只算一次。 */
    @Select("""
            SELECT COUNT(DISTINCT visitor_key)
            FROM visit_event
            WHERE is_bot = 0 AND created_at >= #{start} AND created_at < #{end}
            """)
    long aggregateUv(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Delete("DELETE FROM visit_event WHERE created_at < #{before} LIMIT 5000")
    int deleteBefore(@Param("before") LocalDateTime before);

    @Select("SELECT COUNT(*) FROM visit_event WHERE created_at < #{before}")
    long countBefore(@Param("before") LocalDateTime before);
}
