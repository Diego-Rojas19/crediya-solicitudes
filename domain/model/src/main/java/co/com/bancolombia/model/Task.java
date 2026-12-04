package co.com.bancolombia.model;

import lombok.*;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Task {
    private UUID id;
    private String title;
    private String description;
    private Priority priority;
    private boolean completed;
}
