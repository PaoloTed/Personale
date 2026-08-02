import os

def replace_in_file(filepath, old, new):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    if old in content:
        content = content.replace(old, new)
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)

def append_to_file(filepath, add_str):
    with open(filepath, 'a', encoding='utf-8') as f:
        f.write(add_str)

# 1. ProgramsListScreen.kt
p_screen = r'app\src\main\java\com\example\calisthenicsapp\ui\programs\ProgramsListScreen.kt'
imports_to_add = """
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.example.calisthenicsapp.ui.theme.NeonBlue
import com.example.calisthenicsapp.ui.theme.NeonLime
import com.example.calisthenicsapp.ui.theme.DarkBackground
import com.example.calisthenicsapp.ui.theme.CardBackground
"""
with open(p_screen, 'r', encoding='utf-8') as f:
    content = f.read()
if 'import androidx.compose.foundation.shape.RoundedCornerShape' not in content:
    content = content.replace('import androidx.compose.foundation.layout.*', 'import androidx.compose.foundation.layout.*\n' + imports_to_add)
    with open(p_screen, 'w', encoding='utf-8') as f:
        f.write(content)

# 2. CalisthenicsViewModel.kt
vm = r'app\src\main\java\com\example\calisthenicsapp\viewmodel\CalisthenicsViewModel.kt'
with open(vm, 'r', encoding='utf-8') as f:
    content = f.read()
if 'import kotlinx.coroutines.flow.asStateFlow' not in content:
    content = content.replace('import kotlinx.coroutines.flow.MutableStateFlow', 'import kotlinx.coroutines.flow.MutableStateFlow\nimport kotlinx.coroutines.flow.asStateFlow')
with open(vm, 'w', encoding='utf-8') as f:
    f.write(content)

# 3. CalisthenicsDao.kt
dao = r'app\src\main\java\com\example\calisthenicsapp\data\dao\CalisthenicsDao.kt'
with open(dao, 'r', encoding='utf-8') as f:
    content = f.read()
if 'clearAllHistory' not in content:
    new_methods = """
    @Query("DELETE FROM workout_history")
    suspend fun clearAllHistory()

    @Query("DELETE FROM exercise_logs")
    suspend fun clearAllLogs()
}"""
    content = content.rsplit('}', 1)[0] + new_methods
    with open(dao, 'w', encoding='utf-8') as f:
        f.write(content)

# 4. build.gradle.kts
bg = r'app\build.gradle.kts'
with open(bg, 'r', encoding='utf-8') as f:
    content = f.read()
if 'play-services-wearable' not in content:
    content = content.replace('dependencies {', 'dependencies {\n    implementation("com.google.android.gms:play-services-wearable:18.1.0")\n    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")')
    with open(bg, 'w', encoding='utf-8') as f:
        f.write(content)
