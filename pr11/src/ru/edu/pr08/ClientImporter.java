package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClientImporter {
    private final ClientCsvParser parser = new ClientCsvParser();
    private final ClientValidator validator = new ClientValidator();
    private final ClientRepository repository;

    public ClientImporter(ClientRepository repository) {
        this.repository = repository;
    }

    public ImportResult importFile(Path path) throws IOException {
        ImportResult result = new ImportResult();
        // Храним карточки в порядке обработки. Запишем их после чтения всего файла.
        Map<String, Client> clientsFromFile = new LinkedHashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            reader.readLine(); // Пропускаем заголовок CSV.
            int lineNumber = 1;
            String line = reader.readLine();
            while (line != null) {
                lineNumber++;
                importRow(line, lineNumber, clientsFromFile, result);
                line = reader.readLine();
            }
        }

        for (Client client : clientsFromFile.values()) {
            repository.save(client);
        }
        return result;
    }

    private void importRow(String line, int lineNumber,
                           Map<String, Client> clientsFromFile, ImportResult result) {
        ClientDraft draft;
        try {
            draft = parser.parse(line);
        } catch (IllegalArgumentException error) {
            result.addError(new ImportError(lineNumber, error.getMessage()));
            return; // Заканчиваем обработку этой строки. Цикл продолжится.
        }
        if (draft == null) {
            return; // Пустая строка или комментарий.
        }

        String inn = draft.inn();
        Client oldClient = clientsFromFile.get(inn);
        if (oldClient == null) {
            oldClient = repository.findByInn(inn);
        }

        String name = draft.name();
        String email = draft.email();
        int mergedFields = 0;
        if (oldClient != null) {
            // Вариант 18. Пустое поле оставляет прежнее значение.
            if (name.isEmpty()) {
                name = oldClient.name();
            } else {
                mergedFields++;
            }
            if (email.isEmpty()) {
                email = oldClient.email();
            } else {
                mergedFields++;
            }
        }

        ClientDraft checkedDraft = new ClientDraft(inn, name, email);
        List<String> errors = validator.validate(checkedDraft);
        if (!errors.isEmpty()) {
            result.addError(new ImportError(lineNumber, String.join(", ", errors)));
            return;
        }

        // Обновляем карточку и счётчики только после успешной проверки.
        Client client = new Client(inn, name, email);
        clientsFromFile.put(inn, client);
        result.addAccepted();
        result.recordMergedFields(mergedFields);
    }

    /**
     * Возвращает число непустых полей, применённых при успешных обновлениях по ИНН.
     */
    public int addMergedFields(ImportResult result) {
        return result.mergedFields();
    }
}
