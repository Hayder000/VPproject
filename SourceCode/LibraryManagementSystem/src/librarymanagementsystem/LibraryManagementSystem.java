/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package librarymanagementsystem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 *
 * @author Hayder
 */
public class LibraryManagementSystem {

    public static ArrayList<Object[]> users = new ArrayList<Object[]>();
    public static ArrayList<Object[]> books = new ArrayList<Object[]>();
    public static ArrayList<Object[]> loans = new ArrayList<Object[]>();

    public static ArrayList<Object[]> backupUsers = new ArrayList<Object[]>();
    public static ArrayList<Object[]> backupBooks = new ArrayList<Object[]>();
    public static ArrayList<Object[]> backupLoans = new ArrayList<Object[]>();

    public static int nextUserId = 2;
    public static int nextBookNumber = 1;
    public static Object[] currentUser = null;

    static {
        users.add(new Object[]{1, "admin", "admin", "Administrator", true, ""});
    }

    public static Object[] findUserById(int id) {
        for (int i = 0; i < users.size(); i++) {
            if ((Integer) users.get(i)[0] == id) {
                return users.get(i);
            }
        }
        return null;
    }

    public static Object[] findUserByUsername(String username) {
        for (int i = 0; i < users.size(); i++) {
            if (((String) users.get(i)[1]).equalsIgnoreCase(username)) {
                return users.get(i);
            }
        }
        return null;
    }

    public static Object[] findBookById(String bookId) {
        for (int i = 0; i < books.size(); i++) {
            if (((String) books.get(i)[0]).equalsIgnoreCase(bookId)) {
                return books.get(i);
            }
        }
        return null;
    }

    public static int getDaysLate(String dueDateText) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date due = sdf.parse(dueDateText);
            Date today = sdf.parse(sdf.format(new Date()));
            long diff = today.getTime() - due.getTime();
            if (diff <= 0) {
                return 0;
            }
            return (int) (diff / (1000L * 60 * 60 * 24));
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmLogin().setVisible(true);
            }
        });
    }

}
