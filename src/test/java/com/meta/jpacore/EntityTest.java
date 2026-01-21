package com.meta.jpacore;

import com.meta.jpacore.entity.Memo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class EntityTest {
    EntityManagerFactory emf;
    EntityManager em;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("memo");
        em = emf.createEntityManager();
    }

    @Test
    @DisplayName("EntityTransaction 성공 테스트")
    void test1() {
        EntityTransaction et = em.getTransaction(); // EntityManager에서 Transaction 가져오기
        et.begin(); // Transaction 시작

        try {
            // 저장할 엔터티 객체 생성
            Memo memo = new Memo();
            // memo.setId(4L); // id 식별자 값 detached entity passed to persist // id auto-increment와의 충돌 오류 해결
            memo.setUsername("김메순"); // 유저 이름
            memo.setContents("테스트 코드로 넣는 메모 1"); // 내용 작성

            // 엔터티 매니저가 영속성 컨텍스트에 Entity 관리
            em.persist(memo);

            // 트랜잭션 커밋
            et.commit();
        } catch(Exception e) {
            e.printStackTrace();
            // 실패시 트랜잭션 롤백
            et.rollback();
        } finally {
            em.close();
        }
        emf.close();
    }

    @Test
    @DisplayName("EntityTransaction 실패 테스트")
    void test2() {
        EntityTransaction et = em.getTransaction(); // EntityManager에서 Transaction 가져오기
        et.begin(); // Transaction 시작

        try {
            // 저장할 엔터티 객체 생성
            Memo memo = new Memo();
            memo.setUsername("김메타"); // 유저 이름
            memo.setContents("테스트 코드로 넣는 메모 2"); // 내용 작성

            // 엔터티 매니저가 영속성 컨텍스트에 Entity 관리
            em.persist(memo);

            // 트랜잭션 커밋
            et.commit();
        } catch(Exception e) {
            e.printStackTrace();
            // 실패시 트랜잭션 롤백
            et.rollback();
        } finally {
            em.close();
        }
        emf.close();
    }

    /* Ctrl + Alt + T
    */

    @Test
    @DisplayName("1차 캐시: Entity 저장")
    void test3() {
        EntityTransaction et = em.getTransaction(); // EntityManager에서 Transaction 가져오기
        et.begin(); // Transaction 시작

        try {
            // 저장할 엔터티 객체 생성
            Memo memo = new Memo();
            memo.setId(9L);
            memo.setUsername("김메타9"); // 유저 이름
            memo.setContents("1차 캐시 Entity 저장"); // 내용 작성

            // 엔터티 매니저가 영속성 컨텍스트에 Entity 관리
            em.persist(memo);

            // 트랜잭션 커밋
            et.commit();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
        emf.close();
    }

    @Test
    @DisplayName("1차 캐시 : 캐시 저장소에 해당하는 Id가 존재하지 않는 경우")
    void test4() {
        try {
            Memo memo = em.find(Memo.class, 9L);
            System.out.println("memo.getId() = " + memo.getId());
            System.out.println("memo.getUsername() = " + memo.getUsername());
            System.out.println("memo.Contents() = " + memo.getContents());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
        emf.close();
    }

    @Test
    @DisplayName("1차 캐시 : 캐시 저장소에 해당하는 Id가 존재하는 경우")
    void test5() {
        try {
            Memo memo1 = em.find(Memo.class, 9L);
            System.out.println("memo 9번 조회 후 캐시 저장소에 보관됨.");

            Memo memo2 = em.find(Memo.class, 9L);
            System.out.println("memo.getId() = " + memo2.getId());
            System.out.println("memo.getUsername() = " + memo2.getUsername());
            System.out.println("memo.Contents() = " + memo2.getContents());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
        emf.close();
    }
}
