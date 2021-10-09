APP_HOME=/data

if [ -f "$APP_HOME/nexus_broker.pid" ]; then
    kill `cat $APP_HOME/nexus_broker.pid` > /dev/null 2>&1
    sleep 1
fi

