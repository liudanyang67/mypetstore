package csu.web.mypetstore.persistence;

import csu.web.mypetstore.domain.Log;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LogDao {
    void insertLog(Log log);
}

