package com.interviewforge.goal;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserReminderPreferencesRepository extends JpaRepository<UserReminderPreferences, UUID> { }
