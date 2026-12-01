package com.dam.platform.auth.repository;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

@Mapper
public interface TokenRevocationMapper {
    @Insert("INSERT INTO dam_dpm.sys_token_revocation(token_hash, expires_at) VALUES(#{hash}, #{expiresAt}) ON CONFLICT (token_hash) DO NOTHING")
    int insert(@Param("hash") String hash, @Param("expiresAt") LocalDateTime expiresAt);

    @Select("SELECT COUNT(1) FROM dam_dpm.sys_token_revocation WHERE token_hash=#{hash} AND expires_at > CURRENT_TIMESTAMP")
    int active(@Param("hash") String hash);

    @Delete("DELETE FROM dam_dpm.sys_token_revocation WHERE expires_at <= CURRENT_TIMESTAMP")
    int cleanExpired();
}
