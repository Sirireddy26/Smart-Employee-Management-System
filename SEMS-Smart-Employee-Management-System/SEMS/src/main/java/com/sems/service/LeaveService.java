package com.sems.service;

import com.sems.dao.LeaveDAO;
import com.sems.exception.InvalidDataException;
import com.sems.model.LeaveRequest;
import com.sems.model.LeaveStatus;
import com.sems.model.LeaveType;
import com.sems.util.AuditLogger;

import java.sql.SQLException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class LeaveService {

    /** Annual entitlement per leave type, mirroring a typical Indian SME HR policy. */
    private static final Map<LeaveType, Integer> ANNUAL_QUOTA = new EnumMap<>(LeaveType.class);
    static {
        ANNUAL_QUOTA.put(LeaveType.CASUAL, 12);
        ANNUAL_QUOTA.put(LeaveType.SICK, 10);
        ANNUAL_QUOTA.put(LeaveType.EARNED, 15);
    }

    private final LeaveDAO leaveDAO = new LeaveDAO();

    public int applyForLeave(LeaveRequest leave, String actor) throws InvalidDataException, SQLException {
        if (leave.getFromDate() == null || leave.getToDate() == null) {
            throw new InvalidDataException("Both from-date and to-date are required.");
        }
        if (leave.getToDate().isBefore(leave.getFromDate())) {
            throw new InvalidDataException("To-date cannot be before from-date.");
        }
        long requestedDays = leave.getDurationDays();
        int alreadyTaken = leaveDAO.approvedDaysThisYear(leave.getEmployeeId(), leave.getLeaveType());
        int quota = ANNUAL_QUOTA.get(leave.getLeaveType());
        if (alreadyTaken + requestedDays > quota) {
            throw new InvalidDataException(String.format(
                    "This request exceeds the remaining %s leave balance (%d of %d days already used this year).",
                    leave.getLeaveType(), alreadyTaken, quota));
        }
        int id = leaveDAO.insert(leave);
        AuditLogger.log(actor, "LEAVE_APPLIED", "EmpID=" + leave.getEmployeeId() + " Type=" + leave.getLeaveType()
                + " Days=" + requestedDays);
        return id;
    }

    public void decide(int leaveId, boolean approve, String actor) throws SQLException {
        LeaveStatus newStatus = approve ? LeaveStatus.APPROVED : LeaveStatus.REJECTED;
        leaveDAO.updateStatus(leaveId, newStatus);
        AuditLogger.log(actor, approve ? "LEAVE_APPROVED" : "LEAVE_REJECTED", "LeaveID=" + leaveId);
    }

    public List<LeaveRequest> getAll() throws SQLException {
        return leaveDAO.findAll();
    }

    public List<LeaveRequest> getPending() throws SQLException {
        return leaveDAO.findPending();
    }

    public List<LeaveRequest> getForEmployee(int employeeId) throws SQLException {
        return leaveDAO.findByEmployee(employeeId);
    }

    public int getRemainingBalance(int employeeId, LeaveType type) throws SQLException {
        int used = leaveDAO.approvedDaysThisYear(employeeId, type);
        return Math.max(0, ANNUAL_QUOTA.get(type) - used);
    }

    public int getAnnualQuota(LeaveType type) {
        return ANNUAL_QUOTA.get(type);
    }
}
