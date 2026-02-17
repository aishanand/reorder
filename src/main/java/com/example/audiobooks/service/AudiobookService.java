package com.example.audiobooks.service;

import com.example.audiobooks.dto.AudiobookDto;
import com.example.audiobooks.entity.Audiobook;
import com.example.audiobooks.repository.AudiobookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AudiobookService {

    private static final Logger log = LoggerFactory.getLogger(AudiobookService.class);
    private static final Pattern DATA_FIELD_PATTERN =
            Pattern.compile("data\\[(\\d+)\\]\\[(\\w+)\\]");

    private final AudiobookRepository repo;
    private final JdbcTemplate jdbc;

    public AudiobookService(AudiobookRepository repo, JdbcTemplate jdbc) {
        this.repo = repo;
        this.jdbc = jdbc;
    }

    // ─────────────────────────────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────────────────────────────

    public List<AudiobookDto> findAll() {
        return repo.findAllOrdered().stream()
                .map(AudiobookDto::from)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────
    // REORDER  — fractional indexing, JDBC batch (O(n) writes per drag)
    // ─────────────────────────────────────────────────────────────────────

    @Transactional
    public List<AudiobookDto> reorder(Map<String, String> params) {
        // Parse  data[{id}][readOrder] = newValue
        Map<Long, Double> orderUpdates = new HashMap<>();
        for (Map.Entry<String, String> e : params.entrySet()) {
            Matcher m = DATA_FIELD_PATTERN.matcher(e.getKey());
            if (m.matches() && "readOrder".equals(m.group(2))) {
                orderUpdates.put(Long.parseLong(m.group(1)),
                        Double.parseDouble(e.getValue()));
            }
        }

        if (orderUpdates.isEmpty()) return Collections.emptyList();

        // Batch update — one round trip
        jdbc.batchUpdate(
                "UPDATE audiobook SET read_order = ? WHERE id = ?",
                orderUpdates.entrySet(),
                orderUpdates.size(),
                (ps, entry) -> {
                    ps.setDouble(1, entry.getValue());
                    ps.setLong(2, entry.getKey());
                }
        );

        // Normalise order if values are very close (floating-point erosion after many reorders)
        normaliseIfNeeded();

        return orderUpdates.keySet().stream()
                .map(id -> repo.findById(id).orElseThrow())
                .map(AudiobookDto::from)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────
    // PIN / UNPIN  — moves rows to very top (before all other pinned rows)
    //               or back to their natural position
    // ─────────────────────────────────────────────────────────────────────

    @Transactional
    public List<AudiobookDto> setPinned(List<Long> ids, boolean pinned) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();

        List<Audiobook> books = repo.findAllById(ids);
        if (books.isEmpty()) return Collections.emptyList();

        if (pinned) {
            // Assign each newly-pinned book a readOrder ABOVE (i.e. lower number than) existing pinned rows.
            // We step by -1 so we don't collide.
            double baseOrder = repo.findMinPinnedOrder();   // lowest pinned value currently
            // Assign from baseOrder - ids.size() to baseOrder - 1
            for (int i = 0; i < books.size(); i++) {
                double newOrder = baseOrder - (books.size() - i);
                books.get(i).setReadOrder(newOrder);
                books.get(i).setPinned(true);
            }
        } else {
            // Unpin: place after all currently-pinned rows, before unpinned rows
            double maxPinned   = repo.findMaxPinnedOrder();
            double minUnpinned = repo.findMinUnpinnedOrder();
            double gap         = (minUnpinned - maxPinned) / (books.size() + 1);

            for (int i = 0; i < books.size(); i++) {
                books.get(i).setReadOrder(maxPinned + gap * (i + 1));
                books.get(i).setPinned(false);
            }
        }

        repo.saveAll(books);
        normaliseIfNeeded();

        return books.stream().map(AudiobookDto::from).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────────────────────────────

    @Transactional
    public List<AudiobookDto> create(Map<String, String> params) {
        Map<String, String> fields = extractFields(params, "0");

        Audiobook book = new Audiobook();
        book.setTitle(fields.getOrDefault("title", "Untitled"));
        book.setAuthor(fields.getOrDefault("author", "Unknown"));
        book.setGenre(fields.getOrDefault("genre", "General"));
        book.setDurationMin(parseInt(fields.getOrDefault("durationMin", "0")));

        String orderStr = fields.get("readOrder");
        if (orderStr == null || orderStr.isBlank()) {
            // Append at end
            double max = jdbc.queryForObject(
                    "SELECT COALESCE(MAX(read_order), 0) FROM audiobook", Double.class);
            book.setReadOrder(max + 1.0);
        } else {
            book.setReadOrder(Double.parseDouble(orderStr));
        }

        return List.of(AudiobookDto.from(repo.save(book)));
    }

    // ─────────────────────────────────────────────────────────────────────
    // EDIT
    // ─────────────────────────────────────────────────────────────────────

    @Transactional
    public List<AudiobookDto> edit(Map<String, String> params) {
        Map<Long, Map<String, String>> rowMap = extractAllRows(params);
        List<Audiobook> updated = new ArrayList<>();

        for (Map.Entry<Long, Map<String, String>> e : rowMap.entrySet()) {
            Audiobook book = repo.findById(e.getKey()).orElseThrow();
            Map<String, String> fields = e.getValue();

            if (fields.containsKey("title"))       book.setTitle(fields.get("title"));
            if (fields.containsKey("author"))      book.setAuthor(fields.get("author"));
            if (fields.containsKey("genre"))       book.setGenre(fields.get("genre"));
            if (fields.containsKey("durationMin")) book.setDurationMin(parseInt(fields.get("durationMin")));
            if (fields.containsKey("readOrder"))   book.setReadOrder(Double.parseDouble(fields.get("readOrder")));

            updated.add(repo.save(book));
        }

        return updated.stream().map(AudiobookDto::from).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────────────────────────────

    @Transactional
    public void delete(Map<String, String> params) {
        Set<Long> ids = new HashSet<>();
        Pattern p = Pattern.compile("data\\[(\\d+)\\](?:\\[.*\\])?");
        for (String key : params.keySet()) {
            Matcher m = p.matcher(key);
            if (m.matches()) ids.add(Long.parseLong(m.group(1)));
        }
        if (!ids.isEmpty()) repo.deleteAllById(ids);
    }

    // ─────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Resets readOrder to 1, 2, 3 ... (pinned first) when floating-point values
     * are within 0.001 of each other (precision erosion after many reorders).
     */
    private void normaliseIfNeeded() {
        Long tooClose = jdbc.queryForObject(
            """
            SELECT COUNT(*) FROM (
              SELECT read_order, LAG(read_order) OVER (ORDER BY pinned DESC, read_order) AS prev
              FROM audiobook
            ) t WHERE ABS(read_order - COALESCE(prev, read_order - 999)) < 0.001
            """, Long.class);

        if (tooClose != null && tooClose > 0) {
            log.info("Normalising read_order due to precision erosion ({} conflicts)", tooClose);
            jdbc.update("""
                UPDATE audiobook SET read_order = sub.rn
                FROM (
                  SELECT id, ROW_NUMBER() OVER (ORDER BY pinned DESC, read_order) AS rn
                  FROM audiobook
                ) sub
                WHERE audiobook.id = sub.id
                """);
        }
    }

    private Map<Long, Map<String, String>> extractAllRows(Map<String, String> params) {
        Map<Long, Map<String, String>> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : params.entrySet()) {
            Matcher m = DATA_FIELD_PATTERN.matcher(e.getKey());
            if (m.matches()) {
                long rowId = Long.parseLong(m.group(1));
                result.computeIfAbsent(rowId, k -> new HashMap<>())
                      .put(m.group(2), e.getValue());
            }
        }
        return result;
    }

    private Map<String, String> extractFields(Map<String, String> params, String rowKey) {
        Map<String, String> fields = new HashMap<>();
        String prefix = "data[" + rowKey + "][";
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (e.getKey().startsWith(prefix)) {
                String field = e.getKey().substring(prefix.length(), e.getKey().length() - 1);
                fields.put(field, e.getValue());
            }
        }
        return fields;
    }

    private int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException ex) { return 0; }
    }
}
