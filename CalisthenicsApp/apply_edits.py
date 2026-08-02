import json
import os
import shutil

transcript_path = r'C:\Users\Paolo Tedesco\.gemini\antigravity-ide\brain\b451b343-7050-4d09-8f68-8789d0651b8f\.system_generated\logs\transcript_full.jsonl'
target_file = 'CalisthenicsViewModel.kt'

changes_to_apply = []

with open(transcript_path, 'r', encoding='utf-8') as f:
    for line in f:
        try:
            data = json.loads(line)
            if 'tool_calls' in data:
                for call in data['tool_calls']:
                    if call['name'] in ['replace_file_content', 'multi_replace_file_content']:
                        args = call['args']
                        if target_file in args.get('TargetFile', ''):
                            changes_to_apply.append(args)
        except:
            pass

print('Found', len(changes_to_apply), 'edits in transcript')

filepath = r'c:\Users\Paolo Tedesco\OneDrive - Assa Abloy Inc\Desktop\Universita\Personale\Allenamento\Personale\CalisthenicsApp\app\src\main\java\com\example\calisthenicsapp\viewmodel\CalisthenicsViewModel.kt'

shutil.copyfile('CalisthenicsViewModel_backup.kt', filepath)

with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read().replace('\r\n', '\n')

success_count = 0
for i, args in enumerate(changes_to_apply):
    if 'ReplacementContent' in args and 'TargetContent' in args:
        target = args['TargetContent'].replace('\r\n', '\n')
        replacement = args['ReplacementContent'].replace('\r\n', '\n')
        if target in content:
            content = content.replace(target, replacement)
            success_count += 1
    elif 'ReplacementChunks' in args:
        for chunk in args['ReplacementChunks']:
            target = chunk['TargetContent'].replace('\r\n', '\n')
            replacement = chunk['ReplacementContent'].replace('\r\n', '\n')
            if target in content:
                content = content.replace(target, replacement)
                success_count += 1

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print('Applied', success_count, 'chunks successfully.')
