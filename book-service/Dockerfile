FROM tomcat:10.1-jdk21
LABEL app="book-service"
RUN rm -rf /usr/local/tomcat/webapps/*
COPY book-service.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
