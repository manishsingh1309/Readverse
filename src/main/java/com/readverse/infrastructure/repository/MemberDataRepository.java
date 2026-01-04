package com.readverse.infrastructure.repository;

import com.readverse.domain.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Member entity data access
 * Handles member authentication and profile management queries
 */
@Repository
public interface MemberDataRepository extends JpaRepository<Member, Long> {
    
    Optional<Member> findByMemberHandle(String memberHandle);
    
    Optional<Member> findByEmailAddress(String emailAddress);
    
    @Query("SELECT m FROM Member m WHERE m.memberHandle = :identifier OR m.emailAddress = :identifier")
    Optional<Member> locateMemberByCredential(@Param("identifier") String identifier);
    
    @Query("SELECT m FROM Member m WHERE m.accountActiveStatus = true AND m.accountSuspendedFlag = false")
    List<Member> retrieveAllActiveMembers();
    
    @Query("SELECT m FROM Member m WHERE m.identityVerifiedFlag = true")
    List<Member> retrieveVerifiedMembers();
    
    @Query("SELECT COUNT(m) FROM Member m WHERE m.accountActiveStatus = true")
    Long countActiveAccounts();
    
    boolean existsByMemberHandle(String memberHandle);
    
    boolean existsByEmailAddress(String emailAddress);
    
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM Member m " +
           "WHERE (m.memberHandle = :handle OR m.emailAddress = :email) AND m.memberId <> :excludeId")
    boolean checkDuplicateCredentials(@Param("handle") String handle, 
                                     @Param("email") String email, 
                                     @Param("excludeId") Long excludeId);
}
