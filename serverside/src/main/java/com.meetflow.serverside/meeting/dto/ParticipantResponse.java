package com.meetflow.serverside.meeting.dto;


import com.meetflow.serverside.meeting.entity.AttendanceStatus;

public record ParticipantResponse(Long id,
                                  String email,
                                  AttendanceStatus attendance) {

}