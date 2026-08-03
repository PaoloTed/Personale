import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = 'text = "Prossimo:\\n",'
good_text = 'text = "Prossimo:\\n$nextActionText",'

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed!")
else:
    print("Not found")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
