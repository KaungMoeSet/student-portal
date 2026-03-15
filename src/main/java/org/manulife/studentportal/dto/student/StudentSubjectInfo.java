package org.manulife.studentportal.dto.student;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StudentSubjectInfo {
	private String subject;
	private String subjectCode;
	private String teacher;
}
