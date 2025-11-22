package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa;


import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;
import java.util.stream.Collectors;



/**
 * Converts a complex domain object (char[][]) into a simple type (String)
 * that JPA can store in the database, and vice-versa.
 *
 * @see <a href="https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#repositories.attributes-and-converters">Spring Data JPA Reference: Attributes and Converters</a>
 * @see jakarta.persistence.AttributeConverter
 */
@Converter
public class GridConverter implements AttributeConverter<String[][], String> {

    private static final String CELL_SEPARATOR = ",";
    private static final String ROW_SEPARATOR = "|";
    private static final int GRID_SIZE = 3;

    @Override
    public String convertToDatabaseColumn(String[][] domainGrid) {
        if (domainGrid == null) return null;

        return Arrays.stream(domainGrid)
                .map(row -> Arrays.stream(row)
                        .map(cell -> cell == null ? "null" : cell) // store null as string
                        .collect(Collectors.joining(CELL_SEPARATOR))
                )
                .collect(Collectors.joining(ROW_SEPARATOR));
    }

    @Override
    public String[][] convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) return new String[GRID_SIZE][GRID_SIZE];

        String[][] grid = new String[GRID_SIZE][GRID_SIZE];
        String[] rows = dbData.split("\\" + ROW_SEPARATOR);

        for (int i = 0; i < GRID_SIZE; i++) {
            String[] cells = rows[i].split(CELL_SEPARATOR);
            for (int j = 0; j < GRID_SIZE; j++) {
                grid[i][j] = "null".equals(cells[j]) ? null : cells[j];
            }
        }
        return grid;
    }
}