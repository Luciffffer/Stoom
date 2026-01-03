package be.kdg.ipj3.chess.backend.domain.match.board;

import java.util.Objects;

public class LastMove {
    private final Square from;
    private final Square to;
    private final Piece.PieceType pieceMoved;
    private final Color colorMoved;
    private final String previousFen;
    private final Piece.PieceType capturedPiece;
    private final boolean isEnPassant;
    private final boolean isCastling;
    private final Piece.PieceType promotionPiece;

    public LastMove(
            // Basic movement
            Square from,
            Square to,
            Piece.PieceType pieceMoved,
            Color colorMoved,

            // For undo
            String previousFen,

            // Special moves
            Piece.PieceType capturedPiece,
            boolean isEnPassant,
            boolean isCastling,
            Piece.PieceType promotionPiece
    ) {
        this.from = from;
        this.to = to;
        this.pieceMoved = pieceMoved;
        this.colorMoved = colorMoved;
        this.previousFen = previousFen;
        this.capturedPiece = capturedPiece;
        this.isEnPassant = isEnPassant;
        this.isCastling = isCastling;
        this.promotionPiece = promotionPiece;
    }

    public Square getFrom() {
        return from;
    }

    public Square getTo() {
        return to;
    }

    public Piece.PieceType getPieceMoved() {
        return pieceMoved;
    }

    public Color getColorMoved() {
        return colorMoved;
    }

    public String getPreviousFen() {
        return previousFen;
    }

    public Piece.PieceType getCapturedPiece() {
        return capturedPiece;
    }

    public boolean isEnPassant() {
        return isEnPassant;
    }

    public boolean isCastling() {
        return isCastling;
    }

    public Piece.PieceType getPromotionPiece() {
        return promotionPiece;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (LastMove) obj;
        return Objects.equals(this.from, that.from) &&
                Objects.equals(this.to, that.to) &&
                Objects.equals(this.pieceMoved, that.pieceMoved) &&
                Objects.equals(this.colorMoved, that.colorMoved) &&
                Objects.equals(this.previousFen, that.previousFen) &&
                Objects.equals(this.capturedPiece, that.capturedPiece) &&
                this.isEnPassant == that.isEnPassant &&
                this.isCastling == that.isCastling &&
                Objects.equals(this.promotionPiece, that.promotionPiece);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, pieceMoved, colorMoved, previousFen, capturedPiece, isEnPassant, isCastling, promotionPiece);
    }

    @Override
    public String toString() {
        return "LastMove[" +
                "from=" + from + ", " +
                "to=" + to + ", " +
                "pieceMoved=" + pieceMoved + ", " +
                "colorMoved=" + colorMoved + ", " +
                "previousFen=" + previousFen + ", " +
                "capturedPiece=" + capturedPiece + ", " +
                "isEnPassant=" + isEnPassant + ", " +
                "isCastling=" + isCastling + ", " +
                "promotionPiece=" + promotionPiece + ']';
    }

    static class LastMoveBuilder {
        private Square from;
        private Square to;
        private Piece.PieceType pieceMoved;
        private Color colorMoved;
        private String previousFen;
        private Piece.PieceType capturedPiece;
        private boolean isEnPassant;
        private boolean isCastling;
        private Piece.PieceType promotionPiece;

        public LastMoveBuilder from(Square from) {
            this.from = from;
            return this;
        }

        public LastMoveBuilder to(Square to) {
            this.to = to;
            return this;
        }

        public LastMoveBuilder pieceMoved(Piece.PieceType pieceMoved) {
            this.pieceMoved = pieceMoved;
            return this;
        }

        public LastMoveBuilder previousFen(String previousFen) {
            this.previousFen = previousFen;
            return this;
        }

        public LastMoveBuilder isEnPassant(boolean isEnPassant) {
            this.isEnPassant = isEnPassant;
            return this;
        }

        public LastMoveBuilder isCastling(boolean isCastling) {
            this.isCastling = isCastling;
            return this;
        }

        public LastMoveBuilder promotionPiece(Piece.PieceType promotionPiece) {
            this.promotionPiece = promotionPiece;
            return this;
        }

        public LastMoveBuilder colorMoved(Color colorMoved) {
            this.colorMoved = colorMoved;
            return this;
        }

        public LastMoveBuilder capturedPiece(Piece.PieceType capturedPiece) {
            this.capturedPiece = capturedPiece;
            return this;
        }

        public LastMove build() {
            return new LastMove(from, to, pieceMoved, colorMoved, previousFen, capturedPiece, isEnPassant, isCastling, promotionPiece);
        }
    }
}
