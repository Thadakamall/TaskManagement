package com.TaskManageMent0.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.TaskManageMent0.Entity.Board;
import com.TaskManageMent0.Entity.BoardCard;
import com.TaskManageMent0.Entity.BoardColumn;
import com.TaskManageMent0.Entity.Issue;
import com.TaskManageMent0.Enum.IssueStatus;
import com.TaskManageMent0.Repository.BoardCardRepository;
import com.TaskManageMent0.Repository.BoardColumnRepository;
import com.TaskManageMent0.Repository.BoardRepository;
import com.TaskManageMent0.Repository.IssueRepository;

@Service
public class BoardService {

    @Autowired
    private BoardRepository boardRepo;

    @Autowired
    private BoardColumnRepository boardColumnRepo;

    @Autowired
    private BoardCardRepository boardCardRepo;

    @Autowired
    private IssueRepository issueRepo;

    public Board createBoard(Board board) {
        return boardRepo.save(board);
    }

    public Optional<Board> getByBoardId(Long id) {
        return boardRepo.findById(id);
    }

    public Optional<Board> findById(Long id) {
        return boardRepo.findById(id);
    }

    public List<BoardColumn> getBoardColumns(Long boardId) {
        return boardColumnRepo.findByBoardIdOrderByPostion(boardId);
    }

    public List<BoardCard> getBoardByCards(Long boardId, Long columnId) {
        return boardCardRepo.findByBoardIdAndColumnIdOrderByPostion(boardId, columnId);
    }

    public BoardColumn addColumn(BoardColumn column) {
        return boardColumnRepo.save(column);
    }

    @Transactional
    public BoardCard addIssueToBoard(Long boardId, Long columnId, Long issueId) {
        Issue issue = issueRepo.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + issueId));

        // Remove existing card for this issue (if any)
        boardCardRepo.findByIssueId(issueId).ifPresent(boardCardRepo::delete);

        BoardColumn column = boardColumnRepo.findById(columnId)
                .orElseThrow(() -> new RuntimeException("Column not found: " + columnId));

        // Check WIP limit
        if (column.getWipLimit() != null && column.getWipLimit() > 0) {
            long count = boardCardRepo.countByBoardIdAndColumnId(boardId, columnId);
            if (count >= column.getWipLimit()) {
                throw new RuntimeException("WIP limit exceeded for column: " + column.getName());
            }
        }

        List<BoardCard> existing = boardCardRepo.findByBoardIdAndColumnIdOrderByPostion(boardId, columnId);
        int position = existing.size();

        BoardCard card = new BoardCard();
        card.setBoardId(boardId);
        card.setColumn(column);
        card.setIssueId(issueId);
        card.setPostion(position);

        return boardCardRepo.save(card);
    }

    @Transactional
    public void moveCard(Long boardId, Long toColumnId, Long cardId, int newPosition) {
        BoardCard card = boardCardRepo.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found: " + cardId));

        BoardColumn fromColumn = card.getColumn();
        BoardColumn toColumn = boardColumnRepo.findById(toColumnId)
                .orElseThrow(() -> new RuntimeException("Column not found: " + toColumnId));

        // Check WIP limit on target column
        if (toColumn.getWipLimit() != null && toColumn.getWipLimit() > 0) {
            long count = boardCardRepo.countByBoardIdAndColumnId(boardId, toColumnId);
            if (!Objects.equals(fromColumn.getId(), toColumn.getId()) && count >= toColumn.getWipLimit()) {
                throw new RuntimeException("WIP limit exceeded for column: " + toColumn.getName());
            }
        }

        // Shift cards in source column (fill the gap)
        List<BoardCard> fromCards = boardCardRepo.findByBoardIdAndColumnIdOrderByPostion(boardId, fromColumn.getId());
        for (BoardCard c : fromCards) {
            if (c.getPostion() > card.getPostion()) {
                c.setPostion(c.getPostion() - 1);
                boardCardRepo.save(c);
            }
        }

        // Shift cards in target column (make space)
        List<BoardCard> toCards = boardCardRepo.findByBoardIdAndColumnIdOrderByPostion(boardId, toColumn.getId());
        for (BoardCard c : toCards) {
            if (c.getPostion() >= newPosition) {
                c.setPostion(c.getPostion() + 1);
                boardCardRepo.save(c);
            }
        }

        // Move the card
        card.setColumn(toColumn);
        card.setPostion(newPosition);
        boardCardRepo.save(card);

        // Update issue status to match new column's status
        issueRepo.findById(card.getIssueId()).ifPresent(issue -> updateIssueStatus(issue, toColumn.getStatusKey()));
    }

    private void updateIssueStatus(Issue issue, IssueStatus issueStatus) {
        if (issueStatus == null) return;
        issue.setIssueStatus(issueStatus);
        issueRepo.save(issue);
    }

    @Transactional
    public void reorderColumn(Long boardId, Long columnId, List<Long> orderedCardIds) {
        int position = 0;
        for (Long cid : orderedCardIds) {
            BoardCard card = boardCardRepo.findById(cid)
                    .orElseThrow(() -> new RuntimeException("Card not found: " + cid));
            card.setPostion(position++);
            boardCardRepo.save(card);
        }
    }
}
