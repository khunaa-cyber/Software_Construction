FROM tomcat:10.1-jdk21
LABEL app="frontend-service"
RUN rm -rf /usr/local/tomcat/webapps/*
COPY frontend-service.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
