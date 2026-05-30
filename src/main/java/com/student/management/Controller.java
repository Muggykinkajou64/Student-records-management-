package com.student.management;

import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

public class Controller {

    @FXML private TextField txtName;
    @FXML private TextField txtCourse;
    @FXML private ChoiceBox<YearLevel> cbYear;

    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colCourse;
    @FXML private TableColumn<Student, String> colYear;

    private ObservableList<Student> list = FXCollections.observableArrayList();
    private Connection conn;
    private int selectedId = -1;

    @FXML
    public void initialize() {
        conn = DBConnection.connect();

        // Load Enum options to the ChoiceBox
        cbYear.getItems().setAll(YearLevel.values());

        // Bind model data properties to columns
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colCourse.setCellValueFactory(data -> data.getValue().courseProperty());
        colYear.setCellValueFactory(data -> data.getValue().yearLevelProperty());

        loadData();

        // Table row click event tracking
        table.setOnMouseClicked(e -> {
            Student s = table.getSelectionModel().getSelectedItem();
            if (s != null) {
                selectedId = s.getId();
                txtName.setText(s.getName());
                txtCourse.setText(s.getCourse());

                // Select corresponding ChoiceBox item matching the record string layout description
                for (YearLevel y : YearLevel.values()) {
                    if (y.toString().equals(s.getYearLevel())) {
                        cbYear.setValue(y);
                        break;
                    }
                }
            }
        });
    }

    private void loadData() {
        list.clear();
        try {
            String query = "SELECT * FROM students";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(query);

            while (rs.next()) {
                // Safe extraction using our new Enum decoding method
                int dbYearInt = rs.getInt("year_level");
                String displayYearStr = YearLevel.fromInt(dbYearInt);

                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        displayYearStr
                ));
            }
            table.setItems(list);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void addStudent() {
        if (txtName == null || txtCourse == null || cbYear == null) {
            System.out.println("System Error: UI components are not properly linked to FXML.");
            return;
        }

        if (txtName.getText().trim().isEmpty() || txtCourse.getText().trim().isEmpty() || cbYear.getValue() == null) {
            System.out.println("Validation Error: All entries must be filled.");
            return;
        }

        try {
            String query = "INSERT INTO students(name, course, year_level) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);

            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtCourse.getText().trim());

            // Map the selected enum array position index safely back to a database integer (1-4)
            int yearDbValue = cbYear.getValue().ordinal() + 1;
            pst.setInt(3, yearDbValue);

            pst.executeUpdate();
            loadData();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void updateStudent() {
        if (selectedId == -1) {
            System.out.println("Validation Error: Select a row entry to modify.");
            return;
        }
        if (txtName.getText().trim().isEmpty() || txtCourse.getText().trim().isEmpty() || cbYear.getValue() == null) {
            System.out.println("Validation Error: Fields cannot be left empty.");
            return;
        }

        try {
            String query = "UPDATE students SET name=?, course=?, year_level=? WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(query);

            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtCourse.getText().trim());

            int yearDbValue = cbYear.getValue().ordinal() + 1;
            pst.setInt(3, yearDbValue);
            pst.setInt(4, selectedId);

            pst.executeUpdate();
            loadData();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void deleteStudent() {
        if (selectedId == -1) {
            System.out.println("Validation Error: Choose an entry row context to delete.");
            return;
        }

        try {
            String query = "DELETE FROM students WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, selectedId);

            pst.executeUpdate();
            loadData();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clearFields() {
        txtName.clear();
        txtCourse.clear();
        cbYear.setValue(null);
        selectedId = -1;
    }
}