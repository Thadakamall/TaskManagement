package com.TaskManageMent0.Entity;

import javax.persistence.*;

import com.TaskManageMent0.Enum.IssueStatus;

import lombok.*;

@Entity
@Table(name = "board_columns", indexes = { @Index(columnList = "board_id,postion") })
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BoardColumn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id")
    private Board board;

    private String name;

    @Enumerated(EnumType.STRING)
    private IssueStatus statusKey;

    private Integer postion;
    private Integer wipLimit;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Board getBoard() { return board; }
    public void setBoard(Board board) { this.board = board; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public IssueStatus getStatusKey() { return statusKey; }
    public void setStatusKey(IssueStatus statusKey) { this.statusKey = statusKey; }
    public Integer getPostion() { return postion; }
    public void setPostion(Integer postion) { this.postion = postion; }
    public Integer getWipLimit() { return wipLimit; }
    public void setWipLimit(Integer wipLimit) { this.wipLimit = wipLimit; }
}
