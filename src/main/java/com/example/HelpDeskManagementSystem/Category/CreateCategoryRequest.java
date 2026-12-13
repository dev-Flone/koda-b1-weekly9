package com.example.HelpDeskManagementSystem.Category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(

                @NotBlank(message = "Name is required") @Size(max = 100, message = "Maximum characters is 100") String name,

                @Size(max = 500) String description

) {

}
