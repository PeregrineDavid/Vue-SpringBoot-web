package com.example.cms.visit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.cms.visit.entity.VisitDaily;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface VisitDailyMapper extends BaseMapper<VisitDaily> {

    /** 幂等写入：同一天重复聚合会覆盖而不是累加。 */
    @Insert("""
            INSERT INTO visit_daily (stat_date, page_path, pv, uv)
            VALUES (#{row.statDate}, #{row.pagePath}, #{row.pv}, #{row.uv})
            ON DUPLICATE KEY UPDATE pv = #{row.pv}, uv = #{row.uv}, updated_at = CURRENT_TIMESTAMP
            """)
    int upsert(@Param("row") VisitDaily row);

    @Select("""
            SELECT stat_date AS statDate, page_path AS pagePath, pv, uv
            FROM visit_daily
            WHERE stat_date >= #{from} AND stat_date <= #{to}
            ORDER BY stat_date ASC
            """)
    List<VisitDaily> range(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
