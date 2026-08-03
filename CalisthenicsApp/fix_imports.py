import os

# 1. CalisthenicsRepository.kt
file_path = "app/src/main/java/com/example/calisthenicsapp/data/CalisthenicsRepository.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()
if "import com.example.calisthenicsapp.data.dao.ProgramLastWorkout" not in content:
    content = content.replace(
        "import com.example.calisthenicsapp.data.dao.CalisthenicsDao",
        "import com.example.calisthenicsapp.data.dao.CalisthenicsDao\nimport com.example.calisthenicsapp.data.dao.ProgramLastWorkout"
    )
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

# 2. CalisthenicsViewModel.kt
file_path = "app/src/main/java/com/example/calisthenicsapp/viewmodel/CalisthenicsViewModel.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()
if "import com.example.calisthenicsapp.data.dao.ProgramLastWorkout" not in content:
    content = content.replace(
        "import com.example.calisthenicsapp.data.entities.*",
        "import com.example.calisthenicsapp.data.entities.*\nimport com.example.calisthenicsapp.data.dao.ProgramLastWorkout"
    )
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

print("Imports fixed.")
