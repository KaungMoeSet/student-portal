package org.manulife.studentportal.dto.student;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StudentExamResult {
	private String examCycle;
	private String subject;
	private Integer score;
	private Integer maxMarks;
}
