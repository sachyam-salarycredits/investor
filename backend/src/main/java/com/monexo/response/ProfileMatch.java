package com.monexo.response;

public class ProfileMatch {
	
	private String parameter;
	private Double matchScore;
	private Boolean matchResult;
	public String getParameter() {
		return this.parameter;
	}
	public void setParameter(String parameter) {
		this.parameter = parameter;
	}
	public Double getMatchScore() {
		return this.matchScore;
	}
	public void setMatchScore(Double matchScore) {
		this.matchScore = matchScore;
	}
	public Boolean getMatchResult() {
		return this.matchResult;
	}
	public void setMatchResult(Boolean matchResult) {
		this.matchResult = matchResult;
	}

	@Override
	public String toString() {
		return "ProfileMatch [parameter=" + parameter + ", matchScore=" + matchScore + ", matchResult=" + matchResult
				+ "]";
	}
}
