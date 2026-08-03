import sys

file_path = "app/src/main/java/com/example/calisthenicsapp/data/dao/CalisthenicsDao.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """    @Query("DELETE FROM workout_history")
    suspend fun deleteAllWorkoutHistories()"""

good_text = """    @Query("DELETE FROM workout_history")
    suspend fun deleteAllWorkoutHistories()
    
    @Query("DELETE FROM workout_history WHERE id = :id")
    suspend fun deleteWorkoutHistoryById(id: Long)"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed DAO!")
else:
    print("Not found DAO")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

