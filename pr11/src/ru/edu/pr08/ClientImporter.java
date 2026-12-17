package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Импортирует клиентов
public class ClientImporter {
    private final ClientCsvParser parser = new ClientCsvParser();
    private final ClientValidator validator = new ClientValidator();
    private final ClientRepository repository;

    // Сохраняет репозиторий
    public ClientImporter(ClientRepository repository) {
        this.repository = repository;
    }

    // Импортирует файл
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

    // Обрабатывает строку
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
        List<String> errors = validator.validate(draft);
        if (!errors.isEmpty()) {
            result.addError(new ImportError(lineNumber, String.join(", ", errors)));
            return;
        }

        // Вариант 21. Сохраняем первую корректную карточку для каждого ИНН.
        if (clientsFromFile.containsKey(inn) || repository.findByInn(inn) != null) {
            result.skipDuplicate(inn);
            return;
        }
        clientsFromFile.put(inn, new Client(inn, draft.name(), draft.email()));
        result.addAccepted();
    }

    /**
     * Каждый пропуск даёт один ИНН в порядке чтения файла.
     * @return неизменяемая копия списка пропусков данного импорта
     */
    public List<String> addSkippedDuplicates(ImportResult r) {
        return r.skippedDuplicates();
    }
}
