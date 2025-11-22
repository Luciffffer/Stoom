package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.match.jpa;

import be.kdg.ipj3.tictactoe.backend.domain.match.Board;
import be.kdg.ipj3.tictactoe.backend.domain.match.BoardId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "boards")
public class JpaBoardEntity {
    @Id
    private UUID id;


    @Convert(converter = GridConverter.class)
    @Column(name = "grid_state", nullable = false, length = 50)
    private String[][] grid;

    protected JpaBoardEntity() {}

    private JpaBoardEntity(UUID id, String[][] grid) {
        this.id = id;
        this.grid = grid;
    }

    public static JpaBoardEntity fromDomain(Board board) {
        return new JpaBoardEntity(
                board.getId().id(),
                board.getGrid()
        );
    }

    public Board toDomain() {
        return new Board(
                new BoardId(this.id),
                this.grid
        );
    }


}
