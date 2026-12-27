import os
import pymysql
import pandas as pd
import numpy as np

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
DATA_FILE = os.path.join(BASE_DIR, "data", "旅游景点.xlsx")

conn = pymysql.connect(
    host=os.environ.get("DB_HOST", "localhost"),
    port=int(os.environ.get("DB_PORT", "3306")),
    user=os.environ.get("DB_USERNAME", "root"),
    password=os.environ.get("DB_PASSWORD", ""),
    database=os.environ.get("DB_NAME", "tourism_visual"),
    charset="utf8mb4",
)
cursor = conn.cursor()

cursor.execute('''
CREATE TABLE IF NOT EXISTS attractions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    city VARCHAR(100) COMMENT '城市',
    name VARCHAR(255) COMMENT '名称',
    star_level VARCHAR(20) COMMENT '星级',
    score DECIMAL(3,1) DEFAULT 0 COMMENT '评分',
    price DECIMAL(10,2) DEFAULT 0 COMMENT '价格',
    sales INT DEFAULT 0 COMMENT '销量',
    province_city_district VARCHAR(255) COMMENT '省/市/区',
    province VARCHAR(100) COMMENT '省份',
    longitude DECIMAL(10,6) DEFAULT 0 COMMENT '经度',
    latitude DECIMAL(10,6) DEFAULT 0 COMMENT '纬度',
    intro TEXT COMMENT '简介',
    is_free TINYINT(1) DEFAULT 0 COMMENT '是否免费 1=免费 0=收费',
    address TEXT COMMENT '具体地址'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='全国旅游景点表';
''')

# Clean up any existing data
cursor.execute('TRUNCATE TABLE attractions')

df = pd.read_excel(DATA_FILE)
cols_fixed = []
for col in df.columns:
    try:
        cols_fixed.append(col.encode('latin-1').decode('utf-8'))
    except:
        cols_fixed.append(col)
df.columns = cols_fixed

# Map column names to DB fields
def extract_province(s):
    if pd.isna(s):
        return ''
    s = str(s)
    return s.split('·')[0] if '·' in s else s

def extract_lat(s):
    try:
        return float(str(s).split(',')[1])
    except:
        return 0.0

def extract_lng(s):
    try:
        return float(str(s).split(',')[0])
    except:
        return 0.0

# Clean star_level - only keep valid values like 3A, 4A, 5A
valid_stars = {'3A', '4A', '5A'}
def clean_star(val):
    if pd.isna(val):
        return '未评级'
    val = str(val).strip()
    return val if val in valid_stars else '未评级'

sql = '''
INSERT INTO attractions 
(city, name, star_level, score, price, sales, province_city_district, province, longitude, latitude, intro, is_free, address)
VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
'''

count = 0
for _, row in df.iterrows():
    city = str(row['城市']) if not pd.isna(row['城市']) else ''
    name = str(row['名称']) if not pd.isna(row['名称']) else ''
    star = clean_star(row['星级'])
    score = pd.to_numeric(row['评分'], errors='coerce')
    score = float(score) if not pd.isna(score) else 0.0
    price = pd.to_numeric(row['价格'], errors='coerce')
    price = float(price) if not pd.isna(price) else 0.0
    sales = pd.to_numeric(row['销量'], errors='coerce')
    sales = int(float(sales)) if not pd.isna(sales) else 0
    pcd = str(row['省/市/区']) if not pd.isna(row['省/市/区']) else ''
    province = extract_province(row['省/市/区'])
    lng = extract_lng(row['坐标'])
    lat = extract_lat(row['坐标'])
    intro = str(row['简介']) if not pd.isna(row['简介']) else ''
    is_free = 1 if row['是否免费'] == True else 0
    addr = str(row['具体地址']) if not pd.isna(row['具体地址']) else ''
    
    cursor.execute(sql, (city, name, star, score, price, sales, pcd, province, lng, lat, intro, is_free, addr))
    count += 1
    if count % 500 == 0:
        conn.commit()
        print(f'Imported {count} records...')

conn.commit()
print(f'Done! Total {count} records imported.')

# Verify
cursor.execute('SELECT COUNT(*) FROM attractions')
print(f'Total in DB: {cursor.fetchone()[0]}')

cursor.execute('SELECT * FROM attractions LIMIT 3')
for row in cursor.fetchall():
    print(row)

cursor.close()
conn.close()
