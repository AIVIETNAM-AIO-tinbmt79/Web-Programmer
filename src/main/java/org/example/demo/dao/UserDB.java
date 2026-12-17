package org.example.demo.dao;

import org.example.demo.model.User;
import org.example.demo.util.DBUtil;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;


public class UserDB {

    public static User getUserByEmail(String email) {
        EntityManager emf = DBUtil.getEmFactory().createEntityManager();
        try{
            User user = emf.find(User.class, email);
            return user;
        } finally {
            emf.close();
        }
    }

    public static User selectUser(String email) {
        EntityManager emf = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT u FROM User u "
                    + "WHERE u.email = :email";
        TypedQuery<User> query = emf.createQuery(qString, User.class);
        query.setParameter("email", email);

        User user = null;
        try {
            user = query.getSingleResult();
        } catch (NoResultException e) {
            System.out.println("User not found");
        }finally {
            emf.close();
        }
        return user;
    }

    public static void insert(User user){
        EntityManager emf = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = emf.getTransaction();
        trans.begin();
        try{
            emf.persist(user);
            trans.commit();
        } catch (Exception e){
            System.out.println(e);
            trans.rollback();
        } finally {
            emf.close();
        }
    }

    public static void update(User user){
        EntityManager emf = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = emf.getTransaction();
        trans.begin();
        try{
            emf.merge(user);
            trans.commit();
        }  catch (Exception e){
            System.out.println(e);
            trans.rollback();
        } finally {
            emf.close();
        }
    }

    public static void delete(User user){
        EntityManager emf = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = emf.getTransaction();
        trans.begin();
        try{
            emf.remove(user);
        } catch (Exception e){
            System.out.println(e);
            trans.rollback();
        } finally {
            emf.close();
        }
    }

    public static boolean emailExists(String email){
        User u = selectUser(email);
        return u != null;
    }

}
