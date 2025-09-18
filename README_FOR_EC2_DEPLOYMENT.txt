README.txt
===========

Project: SpringBoot-Naukari-S3-APP
Environment: AWS EC2 (Ubuntu) + RDS + S3

---

1️⃣ Copy JAR file to EC2

From your local machine:

$ cd /path/to/aws-key-pair
$ scp -i NaukariPortalKeyValuePair.pem SpringBoot-Naukari-S3-APP-0.0.1-SNAPSHOT.jar ubuntu@<EC2-Public-IP>:/home/ubuntu/

---

2️⃣ Connect to EC2

$ ssh -i NaukariPortalKeyValuePair.pem ubuntu@<EC2-Public-IP>

---

3️⃣ Check file permissions (optional)

$ ls -l SpringBoot-Naukari-S3-APP-0.0.1-SNAPSHOT.jar
$ chmod 644 SpringBoot-Naukari-S3-APP-0.0.1-SNAPSHOT.jar

---

4️⃣ Run Spring Boot app

$ java -jar SpringBoot-Naukari-S3-APP-0.0.1-SNAPSHOT.jar

- By default, the app runs on port 8080.
- Logs will show: "Tomcat started on port 8080"

---

5️⃣ Security Group Setup

- Open ports in AWS Security Group for this EC2 instance:

  Inbound rules:
  - 22 TCP → 0.0.0.0/0  (SSH)
  - 80 TCP → 0.0.0.0/0  (HTTP)
  - 8080 TCP → 0.0.0.0/0  (Spring Boot App)

- Outbound rules: All traffic allowed (default)

---

6️⃣ Access the app

- Default: http://<EC2-Public-IP>:8080
- If you want to access without typing :8080, use one of these:

  Option 1: Change Spring Boot port to 80
  - Edit `application.properties`:
    server.port=80
  - Run app (requires root privileges):
    $ sudo java -jar SpringBoot-Naukari-S3-APP-0.0.1-SNAPSHOT.jar

  Option 2 (Recommended for production): Use nginx as reverse proxy
  - Install nginx:
    $ sudo apt update
    $ sudo apt install nginx -y
  - Configure nginx to forward port 80 → 8080
  - Start nginx:
    $ sudo systemctl enable nginx
    $ sudo systemctl start nginx
  - Now you can access:
    http://<EC2-Public-IP>/

---

7️⃣ Connect to RDS

- Make sure your EC2 is in the same VPC or has access to RDS subnet.
- In `application.properties` set:

  spring.datasource.url=jdbc:mysql://<RDS-ENDPOINT>:3306/<DB-NAME>
  spring.datasource.username=<USERNAME>
  spring.datasource.password=<PASSWORD>

- Test connection by running the app.

---

8️⃣ Common issues

- `ERR_CONNECTION_TIMED_OUT` → Check Security Group rules (ports open)
- Port 8080 not accessible → Add 8080 in inbound rules or use reverse proxy
- Spring Boot app fails to start → Check Java version (Java 17 recommended)

---

✅ Your app should now be accessible from browser and connected to RDS.

