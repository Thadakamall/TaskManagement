package com.TaskManageMent0.Entity;

import javax.persistence.*;

import lombok.*;

@Entity
@Table(name = "board_cards")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BoardCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long boardId;
    private Long issueId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "column_id")
    private BoardColumn column;

    private Integer postion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBoardId() { return boardId; }
    public void setBoardId(Long boardId) { this.boardId = boardId; }
    public Long getIssueId() { return issueId; }
    public void setIssueId(Long issueId) { this.issueId = issueId; }
    public BoardColumn getColumn() { return column; }
    public void setColumn(BoardColumn column) { this.column = column; }
    public Integer getPostion() { return postion; }
    public void setPostion(Integer postion) { this.postion = postion; }
}
