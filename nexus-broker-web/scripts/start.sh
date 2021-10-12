APP_HOME=/data

sleep 1
# TODO params
PBE_KEY="{}" nohup java  -jar $APP_HOME/fxdx-broker.jar --spring.config.location=$APP_HOME/application.yml > /tmp/fxdx_broker.out 2>&1 & echo $! > $APP_HOME/fxdx_broker.pid
rm $APP_HOME/start.sh