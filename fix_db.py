import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="1234",
        database="web_eshop_db"
    )
    cursor = conn.cursor()
    cursor.execute("ALTER TABLE delivery MODIFY delivery_staff_id VARCHAR(255) NULL;")
    conn.commit()
    print("Successfully altered table delivery to make delivery_staff_id nullable.")
    cursor.close()
    conn.close()
except Exception as e:
    print("Error:", e)
