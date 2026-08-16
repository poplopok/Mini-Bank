import os
import subprocess
import tkinter as tk
from tkinter import filedialog, messagebox

# Проверка ffmpeg
try:
    subprocess.run(["ffmpeg", "-version"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, check=True)
    subprocess.run(["ffprobe", "-version"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, check=True)
except Exception:
    messagebox.showerror("Ошибка", "ffmpeg не найден.\nУстановите:\nbrew install ffmpeg")
    exit()

# Скрываем окно tkinter
root = tk.Tk()
root.withdraw()

# Выбор файла
video_path = filedialog.askopenfilename(
    title="Выберите видео",
    filetypes=[
        ("Видео", "*.mp4 *.mov *.mkv *.avi *.m4v"),
        ("Все файлы", "*.*")
    ]
)

if not video_path:
    exit()

# Пути
folder = os.path.dirname(video_path)
name = os.path.splitext(os.path.basename(video_path))[0]
output = os.path.join(folder, f"{name}_compressed.mp4")

# Размер файла
size = os.path.getsize(video_path)
target_size = size * 0.10  # 10% от исходного

# Получение длительности
duration = float(
    subprocess.check_output([
        "ffprobe",
        "-v", "error",
        "-show_entries", "format=duration",
        "-of", "default=noprint_wrappers=1:nokey=1",
        video_path
    ])
)

# Расчет битрейта
audio_bitrate = 96000  # 96 kbps
video_bitrate = int((target_size * 8 / duration) - audio_bitrate)

# Минимальный битрейт
video_bitrate = max(video_bitrate, 250000)

print("Сжатие...")

subprocess.run([
    "ffmpeg",
    "-y",
    "-i", video_path,
    "-c:v", "libx264",
    "-b:v", str(video_bitrate),
    "-maxrate", str(video_bitrate),
    "-bufsize", str(video_bitrate * 2),
    "-c:a", "aac",
    "-b:a", "96k",
    output
])

messagebox.showinfo("Готово", f"Видео сохранено:\n{output}")