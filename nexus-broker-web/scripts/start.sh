APP_HOME=/data

sleep 1
# TODO params
PBE_KEY="{}" nohup java  -jar $APP_HOME/nexus-broker.jar --spring.config.location=$APP_HOME/application.yml > /tmp/nexus_broker.out 2>&1 & echo $! > $APP_HOME/nexus_broker.pid
rm $APP_HOME/start.sh