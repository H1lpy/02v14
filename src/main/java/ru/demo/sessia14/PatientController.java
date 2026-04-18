package ru.demo.sessia14;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import ru.demo.sessia14.model.Patient;
import ru.demo.sessia14.repository.PatientDao;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class PatientController implements Initializable {

    @FXML public TableColumn<Patient, String> numberpp;
    @FXML public TableColumn<Patient, String> fullName;
    @FXML public TableColumn<Patient, String> address;
    @FXML public TableColumn<Patient, Integer> siteNumber;
    @FXML public TableColumn<Patient, String> dischargeDate;
    @FXML public TableView<Patient> tableView;
    @FXML private TextField searchFullNameField;
    @FXML private ComboBox<String> siteFilterComboBox;
    @FXML private ComboBox<String> sortComboBox;

    private PatientDao patientDao = new PatientDao();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setCellTable();
        initSiteComboBox();
        initSortComboBox();
        setupListeners();
        filterData();
    }

    private void setCellTable() {
        numberpp.setCellValueFactory(new PropertyValueFactory<>("id"));
        fullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        address.setCellValueFactory(new PropertyValueFactory<>("address"));
        siteNumber.setCellValueFactory(new PropertyValueFactory<>("siteNumber"));
        dischargeDate.setCellValueFactory(new PropertyValueFactory<>("dischargeDateString"));
    }

    private void initSiteComboBox() {
        siteFilterComboBox.getItems().add("Все участки");
        List<Patient> all = patientDao.findAll();
        List<String> uniqueSites = all.stream()
                .map(p -> String.valueOf(p.getSiteNumber()))
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        siteFilterComboBox.getItems().addAll(uniqueSites);
        siteFilterComboBox.setValue("Все участки");
    }

    private void initSortComboBox() {
        sortComboBox.getItems().addAll("Без сортировки", "По возрастанию даты", "По убыванию даты");
        sortComboBox.setValue("Без сортировки");
    }

    private void setupListeners() {
        searchFullNameField.textProperty().addListener((obs, old, val) -> filterData());
        siteFilterComboBox.valueProperty().addListener((obs, old, val) -> filterData());
        sortComboBox.valueProperty().addListener((obs, old, val) -> filterData());
    }

    private void filterData() {
        List<Patient> patients = patientDao.findAll();

        // Поиск по ФИО
        String searchText = searchFullNameField.getText();
        if (searchText != null && !searchText.isEmpty()) {
            patients = patients.stream()
                    .filter(p -> p.getFullName() != null && p.getFullName().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Фильтрация по номеру участка
        String selectedSite = siteFilterComboBox.getValue();
        if (selectedSite != null && !selectedSite.equals("Все участки")) {
            int site = Integer.parseInt(selectedSite);
            patients = patients.stream()
                    .filter(p -> p.getSiteNumber() == site)
                    .collect(Collectors.toList());
        }

        // Сортировка по дате выписки
        String sortValue = sortComboBox.getValue();
        if (sortValue != null) {
            if (sortValue.equals("По возрастанию даты")) {
                patients.sort((p1, p2) -> Integer.compare(p1.getDischargeSortValue(), p2.getDischargeSortValue()));
            } else if (sortValue.equals("По убыванию даты")) {
                patients.sort((p1, p2) -> Integer.compare(p2.getDischargeSortValue(), p1.getDischargeSortValue()));
            }
        }

        tableView.getItems().clear();
        tableView.getItems().addAll(patients);
    }

    @FXML
    public void onAddClick(ActionEvent event) {
        showAddDialog();
        refreshSiteComboBox();
        filterData();
    }

    @FXML
    public void onRemoveClick(ActionEvent event) {
        Patient selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для удаления", Alert.AlertType.ERROR);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Удаление записи");
        alert.setContentText("Вы действительно хотите удалить пациента \"" + selected.getFullName() + "\"?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            patientDao.delete(selected);
            refreshSiteComboBox();
            filterData();
            showAlert("Успех", "Запись успешно удалена", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    public void onUpdateClick(ActionEvent event) {
        Patient selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для изменения", Alert.AlertType.ERROR);
            return;
        }
        showEditDialog(selected);
        refreshSiteComboBox();
        filterData();
    }

    private void refreshSiteComboBox() {
        List<Patient> all = patientDao.findAll();
        List<String> uniqueSites = all.stream()
                .map(p -> String.valueOf(p.getSiteNumber()))
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        String currentValue = siteFilterComboBox.getValue();
        siteFilterComboBox.getItems().clear();
        siteFilterComboBox.getItems().add("Все участки");
        siteFilterComboBox.getItems().addAll(uniqueSites);
        if (uniqueSites.contains(currentValue)) {
            siteFilterComboBox.setValue(currentValue);
        } else {
            siteFilterComboBox.setValue("Все участки");
        }
    }

    private void showAddDialog() {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle("Добавление пациента");
        dialog.setHeaderText("Введите данные пациента");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("ФИО");
        TextField addressField = new TextField();
        addressField.setPromptText("Адрес");
        TextField siteNumberField = new TextField();
        siteNumberField.setPromptText("Номер участка");
        TextField dischargeDayField = new TextField();
        dischargeDayField.setPromptText("День выписки (1-31)");
        TextField dischargeMonthField = new TextField();
        dischargeMonthField.setPromptText("Месяц выписки (1-12)");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("ФИО:"), 0, 0);
        grid.add(fullNameField, 1, 0);
        grid.add(new Label("Адрес:"), 0, 1);
        grid.add(addressField, 1, 1);
        grid.add(new Label("Номер участка:"), 0, 2);
        grid.add(siteNumberField, 1, 2);
        grid.add(new Label("День выписки:"), 0, 3);
        grid.add(dischargeDayField, 1, 3);
        grid.add(new Label("Месяц выписки:"), 0, 4);
        grid.add(dischargeMonthField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                try {
                    int siteNumber = Integer.parseInt(siteNumberField.getText());
                    int day = Integer.parseInt(dischargeDayField.getText());
                    int month = Integer.parseInt(dischargeMonthField.getText());
                    if (day < 1 || day > 31) {
                        showAlert("Ошибка", "День должен быть от 1 до 31", Alert.AlertType.ERROR);
                        return null;
                    }
                    if (month < 1 || month > 12) {
                        showAlert("Ошибка", "Месяц должен быть от 1 до 12", Alert.AlertType.ERROR);
                        return null;
                    }
                    return new Patient(fullNameField.getText(), addressField.getText(), siteNumber, day, month);
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Проверьте правильность ввода чисел", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(patient -> {
            patientDao.save(patient);
            showAlert("Успех", "Пациент успешно добавлен", Alert.AlertType.INFORMATION);
        });
    }

    private void showEditDialog(Patient patient) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle("Редактирование пациента");
        dialog.setHeaderText("Измените данные пациента");

        TextField fullNameField = new TextField(patient.getFullName());
        TextField addressField = new TextField(patient.getAddress());
        TextField siteNumberField = new TextField(String.valueOf(patient.getSiteNumber()));
        TextField dischargeDayField = new TextField(String.valueOf(patient.getDischargeDay()));
        TextField dischargeMonthField = new TextField(String.valueOf(patient.getDischargeMonth()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("ФИО:"), 0, 0);
        grid.add(fullNameField, 1, 0);
        grid.add(new Label("Адрес:"), 0, 1);
        grid.add(addressField, 1, 1);
        grid.add(new Label("Номер участка:"), 0, 2);
        grid.add(siteNumberField, 1, 2);
        grid.add(new Label("День выписки:"), 0, 3);
        grid.add(dischargeDayField, 1, 3);
        grid.add(new Label("Месяц выписки:"), 0, 4);
        grid.add(dischargeMonthField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                try {
                    int siteNumber = Integer.parseInt(siteNumberField.getText());
                    int day = Integer.parseInt(dischargeDayField.getText());
                    int month = Integer.parseInt(dischargeMonthField.getText());
                    if (day < 1 || day > 31) {
                        showAlert("Ошибка", "День должен быть от 1 до 31", Alert.AlertType.ERROR);
                        return null;
                    }
                    if (month < 1 || month > 12) {
                        showAlert("Ошибка", "Месяц должен быть от 1 до 12", Alert.AlertType.ERROR);
                        return null;
                    }
                    patient.setFullName(fullNameField.getText());
                    patient.setAddress(addressField.getText());
                    patient.setSiteNumber(siteNumber);
                    patient.setDischargeDay(day);
                    patient.setDischargeMonth(month);
                    return patient;
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Проверьте правильность ввода чисел", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updated -> {
            patientDao.update(updated);
            showAlert("Успех", "Пациент успешно обновлен", Alert.AlertType.INFORMATION);
        });
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}