package com.TaskManageMent0.Controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.TaskManageMent0.Entity.Board;
import com.TaskManageMent0.Entity.BoardCard;
import com.TaskManageMent0.Entity.BoardColumn;
import com.TaskManageMent0.Service.BoardService;

@RestController
@RequestMapping("/api/boards")
public class BoardController {

    @Autowired
    private BoardService boardService;

    @PostMapping
    public ResponseEntity<Board> create(@RequestBody Board board) {
        return ResponseEntity.ok(boardService.createBoard(board));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Optional<Board>> getBoardById(@PathVariable Long id) {
        return ResponseEntity.ok(boardService.getByBoardId(id));
    }

    @GetMapping("/{id}/columns")
    public ResponseEntity<List<BoardColumn>> getBoardColumns(@PathVariable Long id) {
        return ResponseEntity.ok(boardService.getBoardColumns(id));
    }

    @GetMapping("/{boardId}/columns/{columnId}/cards")
    public ResponseEntity<List<BoardCard>> getCards(
            @PathVariable Long boardId,
            @PathVariable Long columnId) {
        return ResponseEntity.ok(boardService.getBoardByCards(boardId, columnId));
    }

    @PostMapping("/{id}/cards")
    public ResponseEntity<BoardCard> addCard(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Long columnId = Long.valueOf(String.valueOf(body.get("columnId")));
        Long issueId = Long.valueOf(String.valueOf(body.get("issueId")));
        return ResponseEntity.ok(boardService.addIssueToBoard(id, columnId, issueId));
    }

    @PostMapping("/{id}/columns")
    public ResponseEntity<BoardColumn> addColumn(
            @PathVariable Long id,
            @RequestBody BoardColumn column) {
        Board board = boardService.findById(id)
                .orElseThrow(() -> new RuntimeException("Board not found: " + id));
        column.setBoard(board);
        return ResponseEntity.ok(boardService.addColumn(column));
    }

    @PutMapping("/{boardId}/cards/{cardId}/move")
    public ResponseEntity<String> moveCard(
            @PathVariable Long boardId,
            @PathVariable Long cardId,
            @RequestParam Long toColumnId,
            @RequestParam int position) {
        boardService.moveCard(boardId, toColumnId, cardId, position);
        return ResponseEntity.ok("Card moved");
    }

    @PutMapping("/{boardId}/columns/{columnId}/reorder")
    public ResponseEntity<String> reorderColumn(
            @PathVariable Long boardId,
            @PathVariable Long columnId,
            @RequestBody List<Long> orderedCardIds) {
        boardService.reorderColumn(boardId, columnId, orderedCardIds);
        return ResponseEntity.ok("Column reordered");
    }
}
