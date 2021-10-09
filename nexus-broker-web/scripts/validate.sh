APP_HOME=/data
PID="$APP_HOME/nexus_broker.pid"

if [ ! -f $PID ]; then
    echo "$PID not exists"
    exit -1;
fi
ps -p `cat $PID`;
r=$?
if [  ${r} -ne 0  ]; then
    echo "Nexus broker is not OK"
else
    echo "Nexus broker is OK"
fi
exit $r
