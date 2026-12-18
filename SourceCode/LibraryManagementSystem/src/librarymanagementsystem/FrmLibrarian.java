/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package librarymanagementsystem;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Hayder
 */
public class FrmLibrarian extends javax.swing.JFrame {

    private ArrayList<Object[]> overdueLoans = new ArrayList<Object[]>();

    public FrmLibrarian() {
        initComponents();
        spnDueDate.setEditor(new JSpinner.DateEditor(spnDueDate, "yyyy-MM-dd"));
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 14);
        spnDueDate.setValue(cal.getTime());

        tblBooks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblOverdue.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tblBooks.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillBookForm();
                }
            }
        });

        tblOverdue.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillOverdueForm();
                }
            }
        });

        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addBook();
            }
        });

        btnUpdate.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateBook();
            }
        });

        btnRemove.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                removeBook();
            }
        });

        btnClear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearBookForm();
            }
        });

        btnBorrow.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                borrowBook();
            }
        });

        btnReturn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                returnBook();
            }
        });

        btnApplyPenalty.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                applyPenalty();
            }
        });

        ActionListener logoutAction = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                LibraryManagementSystem.currentUser = null;
                new FrmLogin().setVisible(true);
                dispose();
            }
        };
        btnLogout.addActionListener(logoutAction);
        btnLogout2.addActionListener(logoutAction);

        loadBooks();
        loadOverdue();
    }

    private void loadBooks() {
        DefaultTableModel model = (DefaultTableModel) tblBooks.getModel();
        model.setRowCount(0);

        for (int i = 0; i < LibraryManagementSystem.books.size(); i++) {
            Object[] b = LibraryManagementSystem.books.get(i);
            model.addRow(new Object[]{b[0], b[1], b[2], b[3], b[4], b[5], String.valueOf(b[6])});
        }
    }

    private void fillBookForm() {
        int row = tblBooks.getSelectedRow();
        if (row < 0) {
            return;
        }
        String bookId = String.valueOf(tblBooks.getValueAt(row, 0));
        Object[] b = LibraryManagementSystem.findBookById(bookId);
        if (b != null) {
            txtTitle.setText((String) b[1]);
            txtAuthor.setText((String) b[2]);
            txtGenre.setText((String) b[3]);
            txtIsbn.setText((String) b[4]);
            txtShelf.setText((String) b[5]);
            txtCopies.setText(String.valueOf(b[6]));
        }
    }

    private void clearBookForm() {
        txtTitle.setText("");
        txtAuthor.setText("");
        txtGenre.setText("");
        txtIsbn.setText("");
        txtShelf.setText("");
        txtCopies.setText("");
        tblBooks.clearSelection();
    }

    private void addBook() {
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String genre = txtGenre.getText().trim();
        String isbn = txtIsbn.getText().trim();
        String shelf = txtShelf.getText().trim();
        String copiesText = txtCopies.getText().trim();

        if (title.isEmpty() || author.isEmpty() || genre.isEmpty() || isbn.isEmpty() || shelf.isEmpty() || copiesText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill in all book fields.");
            return;
        }

        int copies;
        try {
            copies = Integer.parseInt(copiesText);
            if (copies < 0) {
                JOptionPane.showMessageDialog(this, "Copies cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Copies must be a number.");
            return;
        }

        String newId = String.format("B%03d", LibraryManagementSystem.nextBookNumber);
        LibraryManagementSystem.nextBookNumber++;
        LibraryManagementSystem.books.add(new Object[]{newId, title, author, genre, isbn, shelf, copies});

        loadBooks();
        clearBookForm();
        JOptionPane.showMessageDialog(this, "Book added. ID: " + newId);
    }

    private void updateBook() {
        int row = tblBooks.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a book first.");
            return;
        }

        String bookId = String.valueOf(tblBooks.getValueAt(row, 0));
        Object[] b = LibraryManagementSystem.findBookById(bookId);
        if (b == null) {
            return;
        }

        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String genre = txtGenre.getText().trim();
        String isbn = txtIsbn.getText().trim();
        String shelf = txtShelf.getText().trim();
        String copiesText = txtCopies.getText().trim();

        if (title.isEmpty() || author.isEmpty() || genre.isEmpty() || isbn.isEmpty() || shelf.isEmpty() || copiesText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill in all book fields.");
            return;
        }

        int copies;
        try {
            copies = Integer.parseInt(copiesText);
            if (copies < 0) {
                JOptionPane.showMessageDialog(this, "Copies cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Copies must be a number.");
            return;
        }

        b[1] = title;
        b[2] = author;
        b[3] = genre;
        b[4] = isbn;
        b[5] = shelf;
        b[6] = copies;

        loadBooks();
        loadOverdue();
        clearBookForm();
        JOptionPane.showMessageDialog(this, "Book updated.");
    }

    private void removeBook() {
        int row = tblBooks.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a book first.");
            return;
        }

        String bookId = String.valueOf(tblBooks.getValueAt(row, 0));
        Object[] b = LibraryManagementSystem.findBookById(bookId);
        if (b == null) {
            return;
        }

        for (int i = 0; i < LibraryManagementSystem.loans.size(); i++) {
            if (((String) LibraryManagementSystem.loans.get(i)[1]).equalsIgnoreCase(bookId)) {
                JOptionPane.showMessageDialog(this, "Book is currently borrowed.");
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Remove " + b[1] + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        LibraryManagementSystem.books.remove(b);
        loadBooks();
        clearBookForm();
        JOptionPane.showMessageDialog(this, "Book removed.");
    }

    private void loadOverdue() {
        DefaultTableModel model = (DefaultTableModel) tblOverdue.getModel();
        model.setRowCount(0);
        overdueLoans.clear();

        for (int i = 0; i < LibraryManagementSystem.loans.size(); i++) {
            Object[] l = LibraryManagementSystem.loans.get(i);
            String dueDate = (String) l[2];
            int daysLate = LibraryManagementSystem.getDaysLate(dueDate);
            if (daysLate > 0) {
                int memberId = (Integer) l[0];
                String bookId = (String) l[1];
                double penalty = (Double) l[3];
                Object[] book = LibraryManagementSystem.findBookById(bookId);
                String title = (book != null) ? (String) book[1] : "";

                overdueLoans.add(l);
                model.addRow(new Object[]{
                    String.valueOf(memberId),
                    bookId,
                    title,
                    dueDate,
                    String.valueOf(daysLate),
                    String.format("%.2f", penalty)
                });
            }
        }
    }

    private void fillOverdueForm() {
        int row = tblOverdue.getSelectedRow();
        if (row < 0 || row >= overdueLoans.size()) {
            return;
        }
        Object[] l = overdueLoans.get(row);
        txtMemberId.setText(String.valueOf(l[0]));
        txtBookId.setText((String) l[1]);
        txtPenalty.setText(String.format("%.2f", (Double) l[3]));
    }

    private void borrowBook() {
        String memberIdText = txtMemberId.getText().trim();
        String bookId = txtBookId.getText().trim();

        if (memberIdText.isEmpty() || bookId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter member ID and book ID.");
            return;
        }

        int memberId;
        try {
            memberId = Integer.parseInt(memberIdText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Member ID must be a number.");
            return;
        }

        Object[] member = LibraryManagementSystem.findUserById(memberId);
        if (member == null || !((String) member[3]).equals("Member")) {
            JOptionPane.showMessageDialog(this, "Member not found.");
            return;
        }

        if (!(Boolean) member[4]) {
            JOptionPane.showMessageDialog(this, "Member is not authorised to borrow.");
            return;
        }

        Object[] book = LibraryManagementSystem.findBookById(bookId);
        if (book == null) {
            JOptionPane.showMessageDialog(this, "Book not found.");
            return;
        }

        int copies = (Integer) book[6];
        if (copies <= 0) {
            JOptionPane.showMessageDialog(this, "No copies available.");
            return;
        }

        for (int i = 0; i < LibraryManagementSystem.loans.size(); i++) {
            Object[] l = LibraryManagementSystem.loans.get(i);
            if ((Integer) l[0] == memberId && ((String) l[1]).equalsIgnoreCase((String) book[0])) {
                JOptionPane.showMessageDialog(this, "Member already borrowed this book.");
                return;
            }
        }

        String dueDate = new SimpleDateFormat("yyyy-MM-dd").format((Date) spnDueDate.getValue());
        book[6] = copies - 1;
        LibraryManagementSystem.loans.add(new Object[]{memberId, book[0], dueDate, 0.0});

        loadBooks();
        loadOverdue();
        txtBookId.setText("");
        JOptionPane.showMessageDialog(this, "Book borrowed. Due: " + dueDate);
    }

    private void returnBook() {
        String memberIdText = txtMemberId.getText().trim();
        String bookId = txtBookId.getText().trim();

        if (memberIdText.isEmpty() || bookId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter member ID and book ID.");
            return;
        }

        int memberId;
        try {
            memberId = Integer.parseInt(memberIdText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Member ID must be a number.");
            return;
        }

        Object[] found = null;
        for (int i = 0; i < LibraryManagementSystem.loans.size(); i++) {
            Object[] l = LibraryManagementSystem.loans.get(i);
            if ((Integer) l[0] == memberId && ((String) l[1]).equalsIgnoreCase(bookId)) {
                found = l;
                break;
            }
        }

        if (found == null) {
            JOptionPane.showMessageDialog(this, "Loan not found.");
            return;
        }

        double penalty = (Double) found[3];
        Object[] book = LibraryManagementSystem.findBookById((String) found[1]);
        if (book != null) {
            book[6] = (Integer) book[6] + 1;
        }
        LibraryManagementSystem.loans.remove(found);

        loadBooks();
        loadOverdue();
        txtBookId.setText("");
        txtPenalty.setText("");

        if (penalty > 0) {
            JOptionPane.showMessageDialog(this, String.format("Book returned. Penalty: %.2f", penalty));
        } else {
            JOptionPane.showMessageDialog(this, "Book returned.");
        }
    }

    private void applyPenalty() {
        int row = tblOverdue.getSelectedRow();
        if (row < 0 || row >= overdueLoans.size()) {
            JOptionPane.showMessageDialog(this, "Select an overdue row first.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(txtPenalty.getText().trim());
            if (amount < 0) {
                JOptionPane.showMessageDialog(this, "Penalty cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid number.");
            return;
        }

        overdueLoans.get(row)[3] = amount;
        loadOverdue();
        JOptionPane.showMessageDialog(this, "Penalty applied.");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabs = new javax.swing.JTabbedPane();
        pnlBooks = new javax.swing.JPanel();
        pnlBookTable = new javax.swing.JPanel();
        scrollBooks = new javax.swing.JScrollPane();
        tblBooks = new javax.swing.JTable();
        pnlBookDetails = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        txtTitle = new javax.swing.JTextField();
        lblAuthor = new javax.swing.JLabel();
        txtAuthor = new javax.swing.JTextField();
        lblGenre = new javax.swing.JLabel();
        txtGenre = new javax.swing.JTextField();
        lblIsbn = new javax.swing.JLabel();
        txtIsbn = new javax.swing.JTextField();
        lblShelf = new javax.swing.JLabel();
        txtShelf = new javax.swing.JTextField();
        lblCopies = new javax.swing.JLabel();
        txtCopies = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnRemove = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        pnlCirculation = new javax.swing.JPanel();
        pnlLoan = new javax.swing.JPanel();
        lblMemberId = new javax.swing.JLabel();
        txtMemberId = new javax.swing.JTextField();
        lblBookId = new javax.swing.JLabel();
        txtBookId = new javax.swing.JTextField();
        lblDueDate = new javax.swing.JLabel();
        spnDueDate = new javax.swing.JSpinner();
        btnBorrow = new javax.swing.JButton();
        btnReturn = new javax.swing.JButton();
        pnlOverdue = new javax.swing.JPanel();
        scrollOverdue = new javax.swing.JScrollPane();
        tblOverdue = new javax.swing.JTable();
        pnlPenalty = new javax.swing.JPanel();
        lblPenalty = new javax.swing.JLabel();
        txtPenalty = new javax.swing.JTextField();
        btnApplyPenalty = new javax.swing.JButton();
        btnLogout2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("LMS - LIBRARIAN");
        setResizable(false);

        pnlBookTable.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED), "Catalog"));

        tblBooks.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Title", "Author", "Genre", "ISBN", "Shelf", "Copies"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollBooks.setViewportView(tblBooks);

        javax.swing.GroupLayout pnlBookTableLayout = new javax.swing.GroupLayout(pnlBookTable);
        pnlBookTable.setLayout(pnlBookTableLayout);
        pnlBookTableLayout.setHorizontalGroup(
            pnlBookTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookTableLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollBooks, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlBookTableLayout.setVerticalGroup(
            pnlBookTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookTableLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollBooks, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlBookDetails.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED), "Book Details"));

        lblTitle.setText("Title:");

        lblAuthor.setText("Author:");

        lblGenre.setText("Genre:");

        lblIsbn.setText("ISBN:");

        lblShelf.setText("Shelf Location:");

        lblCopies.setText("Copies:");

        btnAdd.setText("Add");

        btnUpdate.setText("Update");

        btnRemove.setText("Remove");

        btnClear.setText("Clear");

        javax.swing.GroupLayout pnlBookDetailsLayout = new javax.swing.GroupLayout(pnlBookDetails);
        pnlBookDetails.setLayout(pnlBookDetailsLayout);
        pnlBookDetailsLayout.setHorizontalGroup(
            pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookDetailsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlBookDetailsLayout.createSequentialGroup()
                        .addComponent(btnAdd)
                        .addGap(18, 18, 18)
                        .addComponent(btnUpdate)
                        .addGap(18, 18, 18)
                        .addComponent(btnRemove)
                        .addGap(18, 18, 18)
                        .addComponent(btnClear))
                    .addGroup(pnlBookDetailsLayout.createSequentialGroup()
                        .addGroup(pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTitle)
                            .addComponent(lblGenre)
                            .addComponent(lblShelf))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtShelf, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                            .addComponent(txtGenre)
                            .addComponent(txtTitle))
                        .addGap(30, 30, 30)
                        .addGroup(pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblAuthor)
                            .addComponent(lblIsbn)
                            .addComponent(lblCopies))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtAuthor, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                            .addComponent(txtIsbn)
                            .addComponent(txtCopies))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlBookDetailsLayout.setVerticalGroup(
            pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookDetailsLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitle)
                    .addComponent(txtTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAuthor)
                    .addComponent(txtAuthor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGenre)
                    .addComponent(txtGenre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblIsbn)
                    .addComponent(txtIsbn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblShelf)
                    .addComponent(txtShelf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCopies)
                    .addComponent(txtCopies, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlBookDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd)
                    .addComponent(btnUpdate)
                    .addComponent(btnRemove)
                    .addComponent(btnClear)))
        );

        btnLogout.setText("Logout");

        javax.swing.GroupLayout pnlBooksLayout = new javax.swing.GroupLayout(pnlBooks);
        pnlBooks.setLayout(pnlBooksLayout);
        pnlBooksLayout.setHorizontalGroup(
            pnlBooksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBooksLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlBooksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlBookTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlBookDetails, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlBooksLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnLogout)))
                .addContainerGap())
        );
        pnlBooksLayout.setVerticalGroup(
            pnlBooksLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBooksLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlBookTable, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pnlBookDetails, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnLogout)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tabs.addTab("Book Management", pnlBooks);

        pnlLoan.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED), "Borrow / Return"));

        lblMemberId.setText("Member ID:");

        lblBookId.setText("Book ID:");

        lblDueDate.setText("Due Date:");

        spnDueDate.setModel(new javax.swing.SpinnerDateModel());

        btnBorrow.setText("Borrow");

        btnReturn.setText("Return");

        javax.swing.GroupLayout pnlLoanLayout = new javax.swing.GroupLayout(pnlLoan);
        pnlLoan.setLayout(pnlLoanLayout);
        pnlLoanLayout.setHorizontalGroup(
            pnlLoanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLoanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlLoanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlLoanLayout.createSequentialGroup()
                        .addComponent(btnBorrow)
                        .addGap(18, 18, 18)
                        .addComponent(btnReturn))
                    .addGroup(pnlLoanLayout.createSequentialGroup()
                        .addGroup(pnlLoanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblMemberId)
                            .addComponent(lblDueDate))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlLoanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtMemberId, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                            .addComponent(spnDueDate))
                        .addGap(30, 30, 30)
                        .addComponent(lblBookId)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtBookId, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlLoanLayout.setVerticalGroup(
            pnlLoanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLoanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlLoanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMemberId)
                    .addComponent(txtMemberId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBookId)
                    .addComponent(txtBookId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlLoanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDueDate)
                    .addComponent(spnDueDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlLoanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBorrow)
                    .addComponent(btnReturn))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlOverdue.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED), "Overdue Books"));

        tblOverdue.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Member ID", "Book ID", "Title", "Due Date", "Days Late", "Penalty"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollOverdue.setViewportView(tblOverdue);

        javax.swing.GroupLayout pnlOverdueLayout = new javax.swing.GroupLayout(pnlOverdue);
        pnlOverdue.setLayout(pnlOverdueLayout);
        pnlOverdueLayout.setHorizontalGroup(
            pnlOverdueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlOverdueLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollOverdue, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlOverdueLayout.setVerticalGroup(
            pnlOverdueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlOverdueLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(scrollOverdue, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pnlPenalty.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED), "Penalty"));

        lblPenalty.setText("Penalty Amount:");

        btnApplyPenalty.setText("Apply Penalty");

        javax.swing.GroupLayout pnlPenaltyLayout = new javax.swing.GroupLayout(pnlPenalty);
        pnlPenalty.setLayout(pnlPenaltyLayout);
        pnlPenaltyLayout.setHorizontalGroup(
            pnlPenaltyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPenaltyLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPenalty)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtPenalty, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnApplyPenalty)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlPenaltyLayout.setVerticalGroup(
            pnlPenaltyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPenaltyLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlPenaltyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPenalty)
                    .addComponent(txtPenalty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnApplyPenalty))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnLogout2.setText("Logout");

        javax.swing.GroupLayout pnlCirculationLayout = new javax.swing.GroupLayout(pnlCirculation);
        pnlCirculation.setLayout(pnlCirculationLayout);
        pnlCirculationLayout.setHorizontalGroup(
            pnlCirculationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCirculationLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlCirculationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlLoan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlOverdue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlPenalty, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCirculationLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnLogout2)))
                .addContainerGap())
        );
        pnlCirculationLayout.setVerticalGroup(
            pnlCirculationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCirculationLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlLoan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlOverdue, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlPenalty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                .addComponent(btnLogout2))
        );

        tabs.addTab("Borrow / Return", pnlCirculation);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabs)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabs, javax.swing.GroupLayout.PREFERRED_SIZE, 421, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(FrmLibrarian.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FrmLibrarian.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FrmLibrarian.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FrmLibrarian.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmLibrarian().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnApplyPenalty;
    private javax.swing.JButton btnBorrow;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnLogout2;
    private javax.swing.JButton btnRemove;
    private javax.swing.JButton btnReturn;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JLabel lblAuthor;
    private javax.swing.JLabel lblBookId;
    private javax.swing.JLabel lblCopies;
    private javax.swing.JLabel lblDueDate;
    private javax.swing.JLabel lblGenre;
    private javax.swing.JLabel lblIsbn;
    private javax.swing.JLabel lblMemberId;
    private javax.swing.JLabel lblPenalty;
    private javax.swing.JLabel lblShelf;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBookDetails;
    private javax.swing.JPanel pnlBookTable;
    private javax.swing.JPanel pnlBooks;
    private javax.swing.JPanel pnlCirculation;
    private javax.swing.JPanel pnlLoan;
    private javax.swing.JPanel pnlOverdue;
    private javax.swing.JPanel pnlPenalty;
    private javax.swing.JScrollPane scrollBooks;
    private javax.swing.JScrollPane scrollOverdue;
    private javax.swing.JSpinner spnDueDate;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblBooks;
    private javax.swing.JTable tblOverdue;
    private javax.swing.JTextField txtAuthor;
    private javax.swing.JTextField txtBookId;
    private javax.swing.JTextField txtCopies;
    private javax.swing.JTextField txtGenre;
    private javax.swing.JTextField txtIsbn;
    private javax.swing.JTextField txtMemberId;
    private javax.swing.JTextField txtPenalty;
    private javax.swing.JTextField txtShelf;
    private javax.swing.JTextField txtTitle;
    // End of variables declaration//GEN-END:variables
}
